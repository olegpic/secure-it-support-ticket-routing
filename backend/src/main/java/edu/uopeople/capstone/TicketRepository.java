package edu.uopeople.capstone;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {
    private final JdbcTemplate jdbc;
    public TicketRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @PostConstruct
    public void initialize() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS tickets (id TEXT PRIMARY KEY, owner TEXT NOT NULL, subject TEXT NOT NULL, description TEXT NOT NULL, status TEXT NOT NULL, predicted_category TEXT, prediction_method TEXT, prediction_version TEXT, final_category TEXT, team TEXT, version INTEGER NOT NULL, created_at TEXT NOT NULL, reviewed_by TEXT)");
        jdbc.execute("CREATE TABLE IF NOT EXISTS audit_events (id INTEGER PRIMARY KEY AUTOINCREMENT, ticket_id TEXT NOT NULL, actor TEXT NOT NULL, action TEXT NOT NULL, predicted_category TEXT, final_category TEXT, created_at TEXT NOT NULL, FOREIGN KEY(ticket_id) REFERENCES tickets(id))");
    }

    private static final RowMapper<Ticket> TICKET_MAPPER = (rs, row) -> new Ticket(
        rs.getString("id"), rs.getString("owner"), rs.getString("subject"), rs.getString("description"),
        rs.getString("status"), rs.getString("predicted_category"), rs.getString("prediction_method"),
        rs.getString("prediction_version"), rs.getString("final_category"), rs.getString("team"),
        rs.getLong("version"), rs.getString("created_at"), rs.getString("reviewed_by"));

    public void insert(Ticket ticket) {
        jdbc.update("INSERT INTO tickets (id, owner, subject, description, status, version, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
            ticket.id(), ticket.owner(), ticket.subject(), ticket.description(), ticket.status(), ticket.version(), ticket.createdAt());
    }

    public Optional<Ticket> find(String id) {
        return jdbc.query("SELECT * FROM tickets WHERE id = ?", TICKET_MAPPER, id).stream().findFirst();
    }

    public List<Ticket> visibleTo(String owner, boolean agent) {
        return agent ? jdbc.query("SELECT * FROM tickets ORDER BY created_at DESC", TICKET_MAPPER)
            : jdbc.query("SELECT * FROM tickets WHERE owner = ? ORDER BY created_at DESC", TICKET_MAPPER, owner);
    }

    public void prediction(String id, Category category, String method, String modelVersion) {
        jdbc.update("UPDATE tickets SET status = 'PENDING_REVIEW', predicted_category = ?, prediction_method = ?, prediction_version = ?, version = version + 1 WHERE id = ? AND status = 'NEEDS_MANUAL_CLASSIFICATION'",
            category.name(), method, modelVersion, id);
    }

    public int review(String id, long expectedVersion, Category category, String agent) {
        return jdbc.update("UPDATE tickets SET status = 'ROUTED', final_category = ?, team = ?, reviewed_by = ?, version = version + 1 WHERE id = ? AND version = ? AND status IN ('PENDING_REVIEW', 'NEEDS_MANUAL_CLASSIFICATION')",
            category.name(), category.team(), agent, id, expectedVersion);
    }

    public void audit(String id, String actor, String action, String predicted, String selected, String at) {
        jdbc.update("INSERT INTO audit_events (ticket_id, actor, action, predicted_category, final_category, created_at) VALUES (?, ?, ?, ?, ?, ?)",
            id, actor, action, predicted, selected, at);
    }

    public List<AuditEvent> auditEvents(String id) {
        return jdbc.query("SELECT id, ticket_id, actor, action, predicted_category, final_category, created_at FROM audit_events WHERE ticket_id = ? ORDER BY id",
            (ResultSet rs, int row) -> mapAudit(rs), id);
    }

    private static AuditEvent mapAudit(ResultSet rs) throws SQLException {
        return new AuditEvent(rs.getLong("id"), rs.getString("ticket_id"), rs.getString("actor"),
            rs.getString("action"), rs.getString("predicted_category"), rs.getString("final_category"), rs.getString("created_at"));
    }

    public record AuditEvent(long id, String ticketId, String actor, String action,
                             String predictedCategory, String finalCategory, String createdAt) {}
}
