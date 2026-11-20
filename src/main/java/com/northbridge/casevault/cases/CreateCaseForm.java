package com.northbridge.casevault.cases;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

//only fields a user is allowed type in
public class CreateCaseForm {

    //fields that will be in the form itself
    @NotBlank @Size(max = 200)
    private String title;

    @NotBlank @Size(max = 5000)
    private String description;

    @NotNull
    private Category category;

    @NotNull
    private Severity severity;

    // Getters and setters so Spring can fill the form in and read it back.
    public String getTitle() {return title;}
    public String getDescription() {return description;}
    public Category getCategory() {return category;}
    public Severity getSeverity() {return severity;}

    public void setTitle(String title) {this.title = title;}
    public void setDescription(String description) {this.description = description;}
    public void setCategory(Category category) {this.category = category;}
    public void setSeverity(Severity severity) {this.severity = severity;}
}
