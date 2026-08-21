package com.bootcamp.expensetracker.controller;

import com.bootcamp.expensetracker.mapper.MonthlyTrendCsv;
import com.bootcamp.expensetracker.mapper.MonthlyTrendRow;
import com.bootcamp.expensetracker.service.CategoryService;
import com.bootcamp.expensetracker.service.ExpenseService;
import com.bootcamp.expensetracker.service.ReportService;
import com.bootcamp.expensetracker.service.TagService;
import com.bootcamp.expensetracker.mapper.BudgetVsActualRow;
import com.bootcamp.expensetracker.mapper.CategorySpendingReport;
import com.bootcamp.expensetracker.mapper.PaymentMethodTotal;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.time.YearMonth;
import java.util.Optional;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final ExpenseService expenseService;
    private final ReportService reportService;

    @GetMapping("/payment-methods")
    public String paymentMethodsReport(
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @AuthenticationPrincipal UserDetails currentUser,
            Model model) {

        Optional<LocalDate> from = parseDateParam(fromDate);
        Optional<LocalDate> to = parseDateParam(toDate);

        List<PaymentMethodTotal> report = expenseService.getPaymentMethodReport(
                currentUser.getUsername(),
                from,
                to
        );

        // Calculate grand total for summary
        java.math.BigDecimal grandTotal = report.stream()
                .map(PaymentMethodTotal::totalSpent)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        model.addAttribute("report", report);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("fromDate", fromDate.orElse(""));
        model.addAttribute("toDate", toDate.orElse(""));

        return "reports/payment-methods";
    }

    @GetMapping("/payment-methods/export")
    public ResponseEntity<String> exportPaymentMethodsCsv(
            @RequestParam Optional<String> fromDate,
            @RequestParam Optional<String> toDate,
            @AuthenticationPrincipal UserDetails currentUser) {

        Optional<LocalDate> from = parseDateParam(fromDate);
        Optional<LocalDate> to = parseDateParam(toDate);

        List<PaymentMethodTotal> report = expenseService.getPaymentMethodReport(
                currentUser.getUsername(),
                from,
                to
        );

        String csv = generatePaymentMethodsCsv(report);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDispositionFormData("attachment", "payment-methods-report.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csv);
    }

    private String generatePaymentMethodsCsv(List<PaymentMethodTotal> report) {
        StringBuilder csv = new StringBuilder();
        csv.append("Payment Method,Total Spent,Transaction Count,Average Amount\n");

        for (PaymentMethodTotal row : report) {
            csv.append(escapeForCsv(row.paymentMethod()))
                    .append(",")
                    .append(row.totalSpent())
                    .append(",")
                    .append(row.transactionCount())
                    .append(",")
                    .append(row.averageAmount() != null ? row.averageAmount() : "")
                    .append("\n");
        }

        return csv.toString();
    }

    private String escapeForCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private Optional<LocalDate> parseDateParam(Optional<String> dateParam) {
        return dateParam
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(LocalDate::parse);
    }

    @GetMapping("/tags")
    public String list(@AuthenticationPrincipal UserDetails currentUser,
                       @RequestParam(required = false) LocalDate from,
                       @RequestParam(required = false) LocalDate to,
                       Model model) {
        String username = currentUser.getUsername();
        model.addAttribute("report",
                expenseService.tagReport(username, from, to));

        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "reports/tags";
    }

    @GetMapping("/tags/csv")
    public ResponseEntity<byte[]> exportCsv(
            @AuthenticationPrincipal UserDetails currentUser,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        String username = currentUser.getUsername();

        byte[] csv = expenseService.exportTagReportCsv(username, from, to);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=tag-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping("/monthly-trend")
    public String monthlyTrend(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        model.addAttribute("rows", reportService.monthlyTrend(currentUser.getUsername()));
        return "reports/monthly-trend";
    }

    @GetMapping("/monthly-trend/export")
    public ResponseEntity<String> exportMonthlyTrend(@AuthenticationPrincipal UserDetails currentUser) {
        List<MonthlyTrendRow> rows = reportService.monthlyTrend(currentUser.getUsername());
        String csv = MonthlyTrendCsv.build(rows);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"monthly-trend.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv);
    }

    @GetMapping("/budget_vs_actual")
    public String view(@RequestParam(required = false) LocalDate from,
                       @RequestParam(required = false) LocalDate to,
                       @AuthenticationPrincipal UserDetails currentUser,
                       Model model) {

        if (from == null || to == null) {
            YearMonth current = YearMonth.now();
            from = current.atDay(1);
            to = current.atEndOfMonth();
        }

        model.addAttribute("from", from);
        model.addAttribute("to", to);

        if (!YearMonth.from(from).equals(YearMonth.from(to))) {
            model.addAttribute("errorMsg", "Please pick start and end date within the same month");
            model.addAttribute("rows", List.of());
            return "reports/budget_vs_actual";
        }

        model.addAttribute("rows", reportService.budgetVsActual(currentUser.getUsername(), from, to));
        return "reports/budget_vs_actual";
    }

    @GetMapping("/budget_vs_actual/csv")
    public void csv(@RequestParam LocalDate from,
                    @RequestParam LocalDate to,
                    @AuthenticationPrincipal UserDetails currentUser,
                    HttpServletResponse response) throws Exception {

        List<BudgetVsActualRow> rows = reportService.budgetVsActual(currentUser.getUsername(), from, to);

        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"budget-vs-actual-" + YearMonth.from(from) + ".csv\"");

        PrintWriter out = response.getWriter();
        out.println("Category,Monthly Limit,Actual Spent,Difference,Status");
        for (BudgetVsActualRow r : rows) {
            out.printf("%s,%.2f,%.2f,%.2f,%s%n",
                    r.category(), r.limit(), r.actual(), r.diff(), r.status());
        }
        out.flush();
    }

    @GetMapping
    public String report(
            @AuthenticationPrincipal UserDetails currentUser,
            @RequestParam Optional<LocalDate> from,
            @RequestParam Optional<LocalDate> to,
            Model model) {

        CategorySpendingReport report = reportService.categorySpending(currentUser.getUsername(), from, to);
        model.addAttribute("reportRows", report.rows());
        model.addAttribute("selectedFrom", from.orElse(null));
        model.addAttribute("selectedTo", to.orElse(null));
        model.addAttribute("resolvedFrom", report.from());
        model.addAttribute("resolvedTo", report.to());
        model.addAttribute("invalidDateRange", report.invalidDateRange());
        model.addAttribute("reportTotal", report.total());

        return "reports/category-spending";
    }

    @GetMapping(value = "/csv", produces = "text/csv")
    public void reportCsv(
            @AuthenticationPrincipal UserDetails currentUser,
            @RequestParam Optional<LocalDate> from,
            @RequestParam Optional<LocalDate> to,
            HttpServletResponse response) throws IOException {

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=category-spending-report.csv");

        try (PrintWriter writer = response.getWriter()) {
            writer.print(reportService.categorySpendingCsv(currentUser.getUsername(), from, to));
        }
    }
}
