import { useState } from 'react';
import AgentList from './components/AgentList';
import SuggestionList from './components/SuggestionList';
import { resetData } from './api/client';
import './App.css';

export default function App() {
  const [resetting, setResetting] = useState(false);

  const handleReset = () => {
    if (!window.confirm('Reset all data to fresh seed state?')) return;
    setResetting(true);
    resetData()
      .then(() => window.location.reload())
      .catch(() => { alert('Reset failed.'); setResetting(false); });
  };

  return (
    <div className="app">
      <header className="header">
        <div className="header__inner">
          <div>
            <h1 className="header__title">ZipRun Ops</h1>
            <p className="header__sub">AI Reassignment Engine</p>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            <button className="btn-reset" onClick={handleReset} disabled={resetting}>
              {resetting ? 'Resetting...' : '↺ Reset Demo'}
            </button>
            <span className="header__live">● LIVE</span>
          </div>
        </div>
      </header>

      <main className="main">
        <div className="layout">
          <div className="layout__left">
            <AgentList />
          </div>
          <div className="layout__right">
            <SuggestionList />
          </div>
        </div>
      </main>
    </div>
  );
}
