"use strict";

const byId = (id) => document.getElementById(id);
const status = byId("status");
const result = byId("result");

function credentials() {
  const username = byId("username").value;
  const password = byId("password").value;
  if (!username || !password) throw new Error("Enter a username and password first.");
  return "Basic " + btoa(String.fromCharCode(...new TextEncoder().encode(username + ":" + password)));
}

async function api(path, options = {}) {
  const response = await fetch(path, {
    method: options.method || "GET",
    headers: {
      Authorization: credentials(),
      ...(options.body ? {"Content-Type": "application/json"} : {})
    },
    body: options.body ? JSON.stringify(options.body) : undefined,
    cache: "no-store",
    credentials: "omit"
  });
  const body = await response.json().catch(() => null);
  status.textContent = `HTTP ${response.status} ${response.ok ? "success" : "error"}`;
  result.textContent = body === null ? "No JSON response." : JSON.stringify(body, null, 2);
  if (!response.ok) throw new Error(`Request failed with HTTP ${response.status}.`);
  return body;
}

async function run(action) {
  try {
    await action();
  } catch (error) {
    status.textContent = error.message;
  }
}

function showTickets(tickets) {
  const list = byId("ticket-list");
  list.replaceChildren();
  if (!tickets.length) {
    list.textContent = "No visible tickets.";
    return;
  }
  for (const ticket of tickets) {
    const row = document.createElement("p");
    const select = document.createElement("button");
    select.type = "button";
    select.textContent = "Select";
    select.addEventListener("click", () => {
      byId("ticket-id").value = ticket.id;
      byId("ticket-version").value = ticket.version;
      status.textContent = `Selected ticket ${ticket.id}.`;
    });
    row.append(select, document.createTextNode(` ${ticket.subject} — ${ticket.status} — ${ticket.id}`));
    list.append(row);
  }
}

byId("clear-credentials").addEventListener("click", () => {
  byId("username").value = "";
  byId("password").value = "";
  status.textContent = "Credentials cleared.";
});

byId("create-form").addEventListener("submit", (event) => {
  event.preventDefault();
  run(async () => {
    const ticket = await api("/api/tickets", {
      method: "POST",
      body: {subject: byId("subject").value, description: byId("description").value}
    });
    byId("ticket-id").value = ticket.id;
    byId("ticket-version").value = ticket.version;
    byId("description").value = "";
  });
});

byId("list-tickets").addEventListener("click", () => run(async () => {
  showTickets(await api("/api/tickets"));
}));

byId("review-form").addEventListener("submit", (event) => {
  event.preventDefault();
  run(async () => {
    const id = byId("ticket-id").value.trim();
    const ticket = await api(`/api/tickets/${encodeURIComponent(id)}/review`, {
      method: "POST",
      body: {category: byId("category").value, expectedVersion: Number(byId("ticket-version").value)}
    });
    byId("ticket-version").value = ticket.version;
  });
});

byId("load-audit").addEventListener("click", () => run(async () => {
  const id = byId("ticket-id").value.trim();
  if (!id) throw new Error("Enter a ticket ID first.");
  await api(`/api/tickets/${encodeURIComponent(id)}/audit`);
}));
