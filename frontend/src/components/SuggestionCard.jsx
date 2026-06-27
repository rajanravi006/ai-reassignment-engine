import { acceptSuggestion, rejectSuggestion } from '../api/client';

export default function SuggestionCard({ suggestion, onAction }) {
  const isReplan = suggestion.triggerReason === 'AGENT_OFFLINE';
  const confidence = Math.round(suggestion.confidence * 100);

  const handle = (fn) => {
    fn(suggestion.id)
      .then(onAction)
      .catch(() => alert('Action failed. Please try again.'));
  };

  return (
    <div className={`suggestion-card ${isReplan ? 'suggestion-card--replan' : ''}`}>
      <div className="suggestion-card__header">
        <div className="suggestion-card__order">
          <span className="order-id">{suggestion.orderId}</span>
          <span className="order-desc">{suggestion.orderDescription}</span>
        </div>
        {isReplan && (
          <span className="replan-badge">⚡ AUTO RE-PLAN</span>
        )}
      </div>

      {suggestion.recommendedAgentId ? (
        <>
          <div className="suggestion-card__agent">
            <span className="label">Recommended</span>
            <span className="agent-pill">
              {suggestion.recommendedAgentName}
              <span className="agent-pill__id">{suggestion.recommendedAgentId}</span>
            </span>
            <span className="label" style={{ marginLeft: '16px' }}>Confidence</span>
            <div className="confidence-wrap">
              <div className="confidence-bar">
                <div
                  className="confidence-fill"
                  style={{
                    width: `${confidence}%`,
                    background: confidence >= 80 ? '#10b981' : confidence >= 50 ? '#f59e0b' : '#ef4444',
                  }}
                />
              </div>
              <span className="confidence-pct">{confidence}%</span>
            </div>
          </div>

          <div className="suggestion-card__reasoning">
            <span className="label">AI Reasoning</span>
            <p className="reasoning-text">{suggestion.reasoning}</p>
          </div>

          <div className="suggestion-card__actions">
            <button className="btn btn-success" onClick={() => handle(acceptSuggestion)}>
              ✓ Accept
            </button>
            <button className="btn btn-danger" onClick={() => handle(rejectSuggestion)}>
              ✗ Reject
            </button>
          </div>
        </>
      ) : (
        <div className="suggestion-card__no-agent">
          <p className="reasoning-text">{suggestion.reasoning}</p>
          <button className="btn btn-secondary" onClick={() => handle(rejectSuggestion)}>
            Dismiss
          </button>
        </div>
      )}
    </div>
  );
}
