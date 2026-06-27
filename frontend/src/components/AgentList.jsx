import { useEffect, useState } from 'react';
import { getAgents, patchAgentStatus } from '../api/client';

const STATUS_STYLE = {
  AVAILABLE: { background: '#d1fae5', color: '#065f46', label: 'AVAILABLE' },
  BUSY:      { background: '#fef3c7', color: '#92400e', label: 'BUSY' },
  OFFLINE:   { background: '#fee2e2', color: '#991b1b', label: 'OFFLINE' },
};

export default function AgentList() {
  const [agents, setAgents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchAgents = () => {
    getAgents()
      .then(r => { setAgents(r.data); setError(null); })
      .catch(() => setError('Failed to load agents.'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchAgents();
    const id = setInterval(fetchAgents, 5000);
    return () => clearInterval(id);
  }, []);

  const markOffline = (agent) => {
    const reason = prompt(`Reason for taking ${agent.name} offline?`);
    if (reason === null) return;
    patchAgentStatus(agent.id, 'OFFLINE', reason)
      .then(fetchAgents)
      .catch(() => alert('Failed to update agent status.'));
  };

  const markAvailable = (agent) => {
    patchAgentStatus(agent.id, 'AVAILABLE', '')
      .then(fetchAgents)
      .catch(() => alert('Failed to update agent status.'));
  };

  if (loading) return <p className="muted">Loading agents...</p>;
  if (error)   return <p className="error">{error}</p>;

  return (
    <div className="card">
      <h2 className="section-title">Agents</h2>
      <table className="table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Status</th>
            <th>Load</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {agents.map(a => {
            const s = STATUS_STYLE[a.status] || STATUS_STYLE.OFFLINE;
            return (
              <tr key={a.id}>
                <td>
                  <span className="agent-name">{a.name}</span>
                  <span className="agent-id">{a.id}</span>
                </td>
                <td>
                  <span className="badge" style={{ background: s.background, color: s.color }}>
                    {s.label}
                  </span>
                </td>
                <td>
                  <div className="load-bar-wrap">
                    <div
                      className="load-bar-fill"
                      style={{ width: `${(a.currentOrderCount / a.maxCapacity) * 100}%` }}
                    />
                  </div>
                  <span className="load-text">{a.currentOrderCount}/{a.maxCapacity}</span>
                </td>
                <td>
                  {a.status !== 'OFFLINE' ? (
                    <button className="btn btn-danger" onClick={() => markOffline(a)}>
                      Go Offline
                    </button>
                  ) : (
                    <button className="btn btn-success" onClick={() => markAvailable(a)}>
                      Restore
                    </button>
                  )}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
