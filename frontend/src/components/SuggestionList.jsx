import { useEffect, useState } from 'react';
import { getSuggestions } from '../api/client';
import SuggestionCard from './SuggestionCard';

export default function SuggestionList() {
  const [suggestions, setSuggestions] = useState([]);
  const [loading, setLoading]         = useState(true);
  const [error, setError]             = useState(null);

  const fetchSuggestions = () => {
    getSuggestions('PENDING')
      .then(r => { setSuggestions(r.data); setError(null); })
      .catch(() => setError('Failed to load suggestions.'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchSuggestions();
    const id = setInterval(fetchSuggestions, 5000);
    return () => clearInterval(id);
  }, []);

  if (loading) return <p className="muted">Loading suggestions...</p>;
  if (error)   return <p className="error">{error}</p>;

  const replans   = suggestions.filter(s => s.triggerReason === 'AGENT_OFFLINE');
  const manual    = suggestions.filter(s => s.triggerReason !== 'AGENT_OFFLINE');

  return (
    <div className="card">
      <div className="section-title-row">
        <h2 className="section-title">Pending Reassignments</h2>
        <span className="count-badge">{suggestions.length}</span>
        {replans.length > 0 && (
          <span className="replan-count">⚡ {replans.length} auto re-plan{replans.length > 1 ? 's' : ''}</span>
        )}
      </div>

      {suggestions.length === 0 && (
        <p className="muted">No pending reassignments. System is clear.</p>
      )}

      {replans.length > 0 && (
        <div className="suggestion-group">
          <p className="group-label">Auto Re-plans (Agent Offline)</p>
          {replans.map(s => (
            <SuggestionCard key={s.id} suggestion={s} onAction={fetchSuggestions} />
          ))}
        </div>
      )}

      {manual.length > 0 && (
        <div className="suggestion-group">
          <p className="group-label">Manual Requests</p>
          {manual.map(s => (
            <SuggestionCard key={s.id} suggestion={s} onAction={fetchSuggestions} />
          ))}
        </div>
      )}
    </div>
  );
}
