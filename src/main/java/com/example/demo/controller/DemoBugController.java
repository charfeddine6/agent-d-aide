package com.example.demo.controller;

import com.example.demo.model.DemoBugDocument;
import com.example.demo.service.DemoBugService;
import com.example.demo.service.JiraService;
import com.example.demo.model.DemoBug;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/demo-bugs")
public class DemoBugController {

    @Autowired
    private DemoBugService demoBugService;

    private final JiraService jiraService;

    public DemoBugController(JiraService jiraService) {
        this.jiraService = jiraService;
    }
    @PostMapping
    public DemoBug createBug(@RequestBody DemoBug bug) {
        return demoBugService.saveBug(bug);
    }

    @GetMapping
    public List<DemoBug> getBugs() {
        return demoBugService.getAllBugs();
    }


    @GetMapping("/jira/bugs")
    public List<DemoBug> fetchAndSaveJiraBugs() throws Exception {
        return jiraService.fetchAndSaveBugs();
    }

    @GetMapping("/search")
    public List<DemoBugDocument> searchBugs(@RequestParam String keyword) {
        return demoBugService.searchBugs(keyword);
    }

}
