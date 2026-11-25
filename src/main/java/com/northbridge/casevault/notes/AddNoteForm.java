package com.northbridge.casevault.notes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddNoteForm {


    //What the type of note is eg "REMEDIATION" or "NOTE"
    @NotNull
    private NoteKind kind;

    //text in the note, not empty and fits the size of the column in the database
    @NotBlank @Size(max = 10000)
    private String body;

    //getters ands setters to fill in form and read it back
    public NoteKind getKind() { return kind; }
    public String getBody() { return body; }

    public void setKind(NoteKind kind) { this.kind = kind; }
    public void setBody(String body) { this.body = body; }
}
