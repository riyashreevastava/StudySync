package com.studysync.dto;

import java.util.ArrayList;
import java.util.List;

public class TechnicalSkillsDTO {
    private List<String> languages = new ArrayList<>();
    private List<String> frameworks = new ArrayList<>();
    private List<String> developerTools = new ArrayList<>();
    private List<String> databases = new ArrayList<>();
    private List<String> other = new ArrayList<>();

    public TechnicalSkillsDTO() {}

    public TechnicalSkillsDTO(List<String> languages, List<String> frameworks, List<String> developerTools, List<String> databases) {
        this.languages = languages != null ? languages : new ArrayList<>();
        this.frameworks = frameworks != null ? frameworks : new ArrayList<>();
        this.developerTools = developerTools != null ? developerTools : new ArrayList<>();
        this.databases = databases != null ? databases : new ArrayList<>();
        this.other = new ArrayList<>();
    }

    public TechnicalSkillsDTO(List<String> languages, List<String> frameworks, List<String> developerTools, List<String> databases, List<String> other) {
        this.languages = languages != null ? languages : new ArrayList<>();
        this.frameworks = frameworks != null ? frameworks : new ArrayList<>();
        this.developerTools = developerTools != null ? developerTools : new ArrayList<>();
        this.databases = databases != null ? databases : new ArrayList<>();
        this.other = other != null ? other : new ArrayList<>();
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages != null ? languages : new ArrayList<>();
    }

    public List<String> getFrameworks() {
        return frameworks;
    }

    public void setFrameworks(List<String> frameworks) {
        this.frameworks = frameworks != null ? frameworks : new ArrayList<>();
    }

    public List<String> getDeveloperTools() {
        return developerTools;
    }

    public void setDeveloperTools(List<String> developerTools) {
        this.developerTools = developerTools != null ? developerTools : new ArrayList<>();
    }

    public List<String> getDatabases() {
        return databases;
    }

    public void setDatabases(List<String> databases) {
        this.databases = databases != null ? databases : new ArrayList<>();
    }

    public List<String> getOther() {
        return other;
    }

    public void setOther(List<String> other) {
        this.other = other != null ? other : new ArrayList<>();
    }
}
