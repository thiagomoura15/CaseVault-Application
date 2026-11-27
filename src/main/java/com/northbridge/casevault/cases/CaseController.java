package com.northbridge.casevault.cases;

import java.util.List;
import java.util.UUID;

import com.northbridge.casevault.evidence.EvidenceService;
import com.northbridge.casevault.notes.AddNoteForm;
import com.northbridge.casevault.notes.NoteKind;
import com.northbridge.casevault.notes.NoteService;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.CurrentUserService;
import com.northbridge.casevault.user.Role;
import com.northbridge.casevault.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

//handles all pages under /cases and it only talks to CaseService and never the repository
@Controller
//all addresses in this class starts with /cases.
@RequestMapping("/cases")
public class CaseController {

    //the four helpers this class uses
    private final CaseService caseService;
    private final AccessPolicy policy;
    private final CurrentUserService currentUser;
    private final UserRepository users;
    private final NoteService notes;
    private final EvidenceService evidence;

    public CaseController(CaseService caseService, AccessPolicy policy,
                          CurrentUserService currentUser, UserRepository users, NoteService notes, EvidenceService evidence) {
        this.caseService = caseService;
        this.policy = policy;
        this.currentUser = currentUser;
        this.users = users;
        this.notes = notes;
        this.evidence = evidence;
    }

    //shows the list of cases, narrowed by an optional search word  and status
    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) CaseStatus status, Model model) {
        //find who is logged in
        AppUser user = currentUser.get();
        List<IncidentCase> found;
        if (q == null || q.isBlank()) {
            //no search word, all the cases this user can see
            found = caseService.listForUser(user);
        } else {
            //a search word, only the matching cases this user can see
            found = caseService.searchForUser(user, q);
        }
        //then keep only the chosen status, if one was picked
        found = caseService.filterByStatus(found, status);
        model.addAttribute("cases", found);
        //put the search word and status back in the form
        model.addAttribute("q", q);
        model.addAttribute("selectedStatus", status);
        //the options for the status dropdown
        model.addAttribute("statuses", CaseStatus.values());
        // Tell the page whether to show the "new case" link.
        model.addAttribute("canCreate", policy.canCreate(user));
        //show templates/cases/list.html.
        return "cases/list";
    }

    //shows a blank new-case form when the user opens /cases/new
    @GetMapping("/new")
    public String newForm(Model model) {
        //an empty form object for the page's boxes to fill in
        model.addAttribute("form", new CreateCaseForm());
        //the category and severity are dropdown options
        addChoices(model);
        //show templates/cases/new.html
        return "cases/new";
    }

    //runs when the user submits a new-case form
    @PostMapping
    public String create(@Valid @ModelAttribute("form") CreateCaseForm form,   //@Valid checks the form's rules
                         BindingResult result, Model model) {               //result holds any rule failures
        //if a rule failed then show the form again with the error messages
        if (result.hasErrors()) {
            addChoices(model);
            return "cases/new";
        }
        //if all rules met then create the case as the logged-in user
        IncidentCase c = caseService.createCase(form, currentUser.get());
        //send the browser to the new case's page
        return "redirect:/cases/" + c.getId();
    }

    //shows one case, the id becomes the end of the address eg /cases/1234
    @GetMapping("/{id}")
    public String view(@PathVariable UUID id, Model model) {
        return showCase(id, model, new AddNoteForm());
    }

    //fills in everything the case page needs, used by view and by a failed note.
    private String showCase(UUID id, Model model, AddNoteForm noteForm) {
        AppUser user = currentUser.get();
        //load the case through the access check and 404 if not allowed
        IncidentCase c = caseService.viewCase(id, user);
        model.addAttribute("incidentCase", c);
        //the notes this user may see, an empty form, and whether to show the form
        model.addAttribute("notes", notes.listForCase(id, user));
        model.addAttribute("noteForm", noteForm);
        model.addAttribute("noteKinds", NoteKind.values());
        model.addAttribute("canAddNote", policy.canAddNote(user, c));
        model.addAttribute("evidence", evidence.listForCase(id, user));
        //tell the page whether to show the manager controls
        boolean isManager = policy.canManage(user);
        model.addAttribute("isManager", isManager);
        //managers also need the analyst list and the status options for the dropdowns
        if (isManager) {
            model.addAttribute("analysts", users.findByRole(Role.ANALYST));
            model.addAttribute("statuses", CaseStatus.values());
        }
        //show templates/cases/view.html.
        return "cases/view";
    }

    //runs when someone submits a note, shows the page again with errors if the note is invalid
    @PostMapping("/{id}/notes")
    public String addNote(@PathVariable UUID id,
                          @Valid @ModelAttribute("noteForm") AddNoteForm noteForm,
                          BindingResult result, Model model) {
        if (result.hasErrors()) {
            return showCase(id, model, noteForm);
        }
        notes.addNote(id, noteForm, currentUser.get());
        return "redirect:/cases/" + id;
    }

    //runs when a manager clicks Assign, to assign an analyst to a case,
    //analystId comes from a dropdown
    @PostMapping("/{id}/assign")
    public String assign(@PathVariable UUID id, @RequestParam UUID analystId) {
        //the service checks the user is a case manager and will return a 403 error if not
        caseService.assignAnalyst(id, analystId, currentUser.get());
        //reload the case page to show the change
        return "redirect:/cases/" + id;
    }

    //runs when a manager clicks Update status
    @PostMapping("/{id}/status")
    public String status(@PathVariable UUID id, @RequestParam CaseStatus status) {
        //the service checks the user is a case manager and will return a 403 error if not
        caseService.changeStatus(id, status, currentUser.get());
        //reload the case page to show the change
        return "redirect:/cases/" + id;
    }

    //adds the dropdowns for the new-case form (used in two places, so kept in one method)
    private void addChoices(Model model) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("severities", Severity.values());
    }
}