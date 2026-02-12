package com.example.demo;

import com.example.demo.model.DemoBug;
import com.example.demo.dto.JiraIssue;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class JiraBugMapper {

    public DemoBug fromJiraIssue(JiraIssue issue) {
        DemoBug bug = new DemoBug();
        bug.setJiraKey(issue.getKey());
        bug.setTitle(issue.getFields().getSummary());
        bug.setStatus(issue.getFields().getStatus() != null ? issue.getFields().getStatus().getName() : null);
        bug.setPriority(issue.getFields().getPriority() != null ? issue.getFields().getPriority().getName() : null);
        bug.setDescription(extractDescription(issue.getFields().getDescription()));
        bug.setAnalyzed(false);
        return bug;
    }
    private String extractDescription(Object descriptionObj) {
        if (descriptionObj == null) return null;

        try {
            Map<?, ?> descMap = (Map<?, ?>) descriptionObj;
            List<?> content = (List<?>) descMap.get("content");
            if (content != null) {
                StringBuilder sb = new StringBuilder();
                for (Object c : content) {
                    Map<?, ?> paragraph = (Map<?, ?>) c;
                    List<?> paragraphContent = (List<?>) paragraph.get("content");
                    if (paragraphContent != null) {
                        for (Object textNodeObj : paragraphContent) {
                            Map<?, ?> textNode = (Map<?, ?>) textNodeObj;
                            Object text = textNode.get("text");
                            if (text != null) sb.append(text);
                        }
                    }
                }
                return sb.toString();
            }
        } catch (ClassCastException e) {
            // au cas où Jira envoie un texte simple
            return descriptionObj.toString();
        }

        return null;
    }
}
