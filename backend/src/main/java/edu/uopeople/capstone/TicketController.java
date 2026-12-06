package edu.uopeople.capstone;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService service;
    public TicketController(TicketService service) { this.service = service; }

    public record CreateRequest(@NotBlank @Size(max = 120) String subject,
                                @NotBlank @Size(max = 2000) String description) {}
    public record ReviewRequest(@NotNull Category category, @NotNull @PositiveOrZero Long expectedVersion) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('REQUESTER')")
    public Ticket create(@Valid @RequestBody CreateRequest request, Authentication auth) {
        return service.create(request.subject(), request.description(), auth);
    }

    @GetMapping("/{id}")
    public Ticket get(@PathVariable String id, Authentication auth) { return service.get(id, auth); }

    @GetMapping
    public List<Ticket> list(Authentication auth) { return service.list(auth); }

    @PostMapping("/{id}/review")
    @PreAuthorize("hasRole('AGENT')")
    public Ticket review(@PathVariable String id, @Valid @RequestBody ReviewRequest request, Authentication auth) {
        return service.review(id, request.category(), request.expectedVersion(), auth);
    }

    @GetMapping("/{id}/audit")
    @PreAuthorize("hasRole('AGENT')")
    public List<TicketRepository.AuditEvent> audit(@PathVariable String id, Authentication auth) {
        return service.audit(id, auth);
    }
}
