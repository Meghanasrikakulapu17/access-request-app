import { useEffect, useState } from "react";

const SYSTEMS = ["GITHUB", "AWS", "SLACK", "GOOGLE_WORKSPACE"];

// One helper for all API calls. It adds the X-Role header and turns error responses into exceptions.
async function api(path, role, options = {}) {
  const res = await fetch(path, {
    ...options,
    headers: { "Content-Type": "application/json", "X-Role": role },
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || "Something went wrong");
  return data;
}

const fmt = (iso) => (iso ? new Date(iso).toLocaleString() : "");

export default function App() {
  const [role, setRole] = useState("EMPLOYEE");
  const [userName, setUserName] = useState("");
  const [requests, setRequests] = useState([]);
  const [error, setError] = useState("");
  const [system, setSystem] = useState("GITHUB");
  const [reason, setReason] = useState("");
  const [rejecting, setRejecting] = useState(null); // id of the request being rejected
  const [rejectReason, setRejectReason] = useState("");
  const [history, setHistory] = useState({}); // id -> list of events

  async function load() {
    try {
      setRequests(await api("/api/requests", role));
    } catch (e) {
      setError("Cannot reach the backend. Is it running on port 8080? (" + e.message + ")");
    }
  }
  useEffect(() => { load(); }, []);

  async function run(action) {
    setError("");
    try {
      await action();
      await load();
    } catch (e) {
      setError(e.message);
    }
  }

  const createRequest = (e) => {
    e.preventDefault();
    run(async () => {
      await api("/api/requests", role, {
        method: "POST",
        body: JSON.stringify({ requesterName: userName, system, reason }),
      });
      setReason("");
    });
  };

  const decide = (id, kind, body) =>
    run(async () => {
      await api(`/api/requests/${id}/${kind}`, role, { method: "POST", body: JSON.stringify(body) });
      setRejecting(null);
      setRejectReason("");
      if (history[id]) await showHistory(id); // refresh an open history
    });

  async function showHistory(id) {
    try {
      const events = await api(`/api/requests/${id}/history`, role);
      setHistory((h) => ({ ...h, [id]: events }));
    } catch (e) {
      setError(e.message);
    }
  }

  const hideHistory = (id) => setHistory((h) => { const c = { ...h }; delete c[id]; return c; });

  return (
    <div className="page">
      <div className="bar">
        <h2>Access Request App</h2>
        <div>
          <label>
            Your name:
            <input value={userName} onChange={(e) => setUserName(e.target.value)} placeholder="e.g. Asha" />
          </label>
          <label>
            Role:
            <select value={role} onChange={(e) => setRole(e.target.value)}>
              <option value="EMPLOYEE">Employee</option>
              <option value="MANAGER">Manager</option>
            </select>
          </label>
        </div>
      </div>

      {error && <div className="error">{error}</div>}

      {role === "EMPLOYEE" && (
        <form className="card" onSubmit={createRequest}>
          <h3>New access request</h3>
          <select value={system} onChange={(e) => setSystem(e.target.value)}>
            {SYSTEMS.map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
          <div>
            <textarea rows="2" value={reason} onChange={(e) => setReason(e.target.value)} placeholder="Why do you need this access?" />
          </div>
          <button type="submit">Submit request</button>
        </form>
      )}

      <div className="card">
        <h3>All requests</h3>
        <table>
          <thead>
            <tr><th>ID</th><th>Who</th><th>System</th><th>Reason</th><th>Status</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {requests.length === 0 && <tr><td colSpan="6">No requests yet.</td></tr>}
            {requests.map((r) => (
              <tr key={r.id}>
                <td>{r.id}</td>
                <td>{r.requesterName}</td>
                <td>{r.system}</td>
                <td>
                  {r.reason}
                  {r.rejectionReason && <div><i>Rejected because: {r.rejectionReason}</i></div>}
                </td>
                <td><span className={"badge " + r.status}>{r.status}</span></td>
                <td>
                  {role === "MANAGER" && r.status === "PENDING" && rejecting !== r.id && (
                    <>
                      <button onClick={() => decide(r.id, "approve", { managerName: userName })}>Approve</button>
                      <button onClick={() => setRejecting(r.id)}>Reject</button>
                    </>
                  )}
                  {rejecting === r.id && (
                    <div>
                      <input value={rejectReason} onChange={(e) => setRejectReason(e.target.value)} placeholder="Reason (required)" />
                      <button onClick={() => decide(r.id, "reject", { managerName: userName, reason: rejectReason })}>Confirm reject</button>
                      <button onClick={() => setRejecting(null)}>Cancel</button>
                    </div>
                  )}
                  {history[r.id]
                    ? <button onClick={() => hideHistory(r.id)}>Hide history</button>
                    : <button onClick={() => showHistory(r.id)}>History</button>}
                  {history[r.id] && (
                    <ul className="history">
                      {history[r.id].map((ev) => (
                        <li key={ev.id}>
                          <b>{ev.action}</b> by {ev.actor} on {fmt(ev.createdAt)}
                          {ev.note ? ` (${ev.note})` : ""}
                        </li>
                      ))}
                    </ul>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
