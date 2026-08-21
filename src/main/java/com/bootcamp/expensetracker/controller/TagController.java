package com.bootcamp.expensetracker.controller;

import com.bootcamp.expensetracker.model.Tag;
import com.bootcamp.expensetracker.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;
    private final MessageSource messageSource;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("tag", new Tag());
        return "tags/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Tag tag, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "tags/form";
        }
        boolean isNew = tag.getId() == null;
        tagService.save(tag);
        ra.addFlashAttribute("successMsg", msg(isNew ? "tag.flash.added" : "tag.flash.updated"));
        return "redirect:/tags";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("tag", tagService.findById(id));
        return "tags/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        tagService.deleteById(id);
        ra.addFlashAttribute("successMsg", msg("tag.flash.deleted"));
        return "redirect:/tags";
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
