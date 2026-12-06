package edu.uopeople.capstone;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TicketService {
    private static final Pattern SECRET = Pattern.compile("(?i)\\b(password|passcode|token|api[_ -]?key)\\s*[:=]\\s*[^\\s,;]+|\\bBearer\\s+[^\\s,;]+", Pattern.CASE_INSENSITIVE);
    private final TicketRepository tickets;
    private final ClassifierClient classifier;

    public TicketService(TicketRepository tickets, ClassifierClient classifier) {
        this.tickets = tickets;
        this.classifier = classifier;
    }

    public static String redact(String input) {
        return SECRET.matcher(input).replaceAll(match -> {
            String hit = match.group();
            int delimiter = Math.max(hit.indexOf(':'), hit.indexOf('='));
            return delimiter >= 0 ? hit.substring(0, delimiter + 1) + "[REDACTED]" : "Bearer [REDACTED]";
        });
    }

    public Ticket create(String subject, String description, Authentication auth) {
        String cleanSubject = redact(subject.strip());
        String cleanDescription = redact(description.strip());
        if (cleanSubject.isBlank() || cleanDescription.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        String id = UUID.randomUUID().toString();
        tickets.insert(new Ticket(id, auth.getName(), cleanSubject, cleanDescription,
            "NEEDS_MANUAL_CLASSIFICATION", null, null, null, null, null, 0,
            Instant.now().toString(), null));
        ClassifierClient.Prediction prediction = classifier.predict(cleanSubject + "\n" + cleanDescription);
        if (prediction != null) {
            tickets.prediction(id, Category.valueOf(prediction.category()), prediction.method(), prediction.modelVersion());
        }
        return tickets.find(id).orElseThrow();
    }

    public Ticket get(String id, Authentication auth) {
        Ticket ticket = tickets.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!isAgent(auth) && !(isRequester(auth) && ticket.owner().equals(auth.getName()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return ticket;
    }

    public List<Ticket> list(Authentication auth) {
        if (!isRequester(auth) && !isAgent(auth)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return tickets.visibleTo(auth.getName(), isAgent(auth));
    }

    @Transactional
    public Ticket review(String id, Category selected, long expectedVersion, Authentication auth) {
        if (!isAgent(auth)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Ticket before = tickets.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (tickets.review(id, expectedVersion, selected, auth.getName()) != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket has changed or was already routed");
        }
        tickets.audit(id, auth.getName(), "HUMAN_REVIEW", before.predictedCategory(), selected.name(), Instant.now().toString());
        return tickets.find(id).orElseThrow();
    }

    public List<TicketRepository.AuditEvent> audit(String id, Authentication auth) {
        if (!isAgent(auth)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (tickets.find(id).isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return tickets.auditEvents(id);
    }

    private boolean isAgent(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));
    }
    private boolean isRequester(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_REQUESTER"));
    }
}
