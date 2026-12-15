package pattern.prototype;

import pattern.singleton.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

import model.Project;
import model.ProjectVisibility;

import java.util.HashMap;
import java.util.Map;

public class ProjectTemplateRegistry {
    private final Map<String, Project> registry = new HashMap<>();

    public ProjectTemplateRegistry() {
        initialize();
    }

    public void initialize() {
        Project blankTemplate = new Project("TPL-01", "Blank Studio Project", "SYSTEM", ProjectVisibility.PRIVATE);
        blankTemplate.getCompositionStructure().add("Main Scene -> Video Track 1 -> Layer 1");
        Project socialTemplate = new Project("TPL-02", "Social Media Reel 9:16", "SYSTEM", ProjectVisibility.TEAM);
        socialTemplate.getCompositionStructure().add("Intro Scene -> Video Track + Audio Track + Text Overlay Layer");
        registry.put("BLANK", blankTemplate);
        registry.put("SOCIAL", socialTemplate);
    }

    public Project getClone(String templateKey) {
        Project prototype = registry.get(templateKey.toUpperCase());
        if (prototype == null) {
            throw new IllegalArgumentException("Unknown template: " + templateKey);
        }
        return prototype.clone();
    }
}