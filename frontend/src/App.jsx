import React, { useState, useEffect, useCallback } from 'react';
import {
  getRecommendations, getAllPictograms, registerUsage,
  getTopUsed, getContext, createPictogram, deletePictogram
} from './services/api';
import './App.css';

const CATEGORIES = ['', 'Alimentação', 'Emoções', 'Higiene', 'Escola', 'Lazer', 'Comunicação'];

// ── Componente: Card de Pictograma ────────────────────────────
function PictoCard({ item, onClick, showScore = false, selected = false }) {
  return (
    <button
      className={`picto-card ${selected ? 'picto-card--selected' : ''}`}
      onClick={() => onClick(item)}
      title={item.name}
    >
      <span className="picto-emoji">{item.emoji}</span>
      <span className="picto-name">{item.name}</span>
      {showScore && (
        <span className="picto-score">{item.score?.toFixed(1) ?? '–'}</span>
      )}
      {item.usageCount > 0 && (
        <span className="picto-usage">{item.usageCount}×</span>
      )}
    </button>
  );
}

// ── Componente: Barra de Progresso de Relevância ──────────────
function RelevanceBar({ score, max = 100 }) {
  const pct = Math.min(100, (score / max) * 100);
  const color = pct > 70 ? '#22c55e' : pct > 40 ? '#f59e0b' : '#94a3b8';
  return (
    <div className="bar-wrap">
      <div className="bar-fill" style={{ width: `${pct}%`, background: color }} />
    </div>
  );
}

// ── App Principal ─────────────────────────────────────────────
export default function App() {
  const [tab, setTab] = useState('recomendar');         // recomendar | historico | cadastrar
  const [category, setCategory]   = useState('');
  const [query, setQuery]         = useState('');
  const [previous, setPrevious]   = useState(null);    // último selecionado
  const [recommendations, setRecommendations] = useState([]);
  const [topUsed, setTopUsed]     = useState([]);
  const [allPictos, setAllPictos] = useState([]);
  const [context, setContext]     = useState(null);
  const [loading, setLoading]     = useState(false);
  const [sentence, setSentence]   = useState([]);       // sequência montada
  const [newPicto, setNewPicto]   = useState({ name: '', category: 'Alimentação', emoji: '🖼️' });
  const [feedback, setFeedback]   = useState('');

  // ── Busca recomendações ──────────────────────────────────────
  const fetchRecommendations = useCallback(async () => {
    setLoading(true);
    try {
      const data = await getRecommendations({ category, query, previous: previous?.name });
      setRecommendations(data);
    } catch { setFeedback('Erro ao buscar recomendações.'); }
    finally { setLoading(false); }
  }, [category, query, previous]);

  useEffect(() => { fetchRecommendations(); }, [fetchRecommendations]);

  useEffect(() => {
    getTopUsed().then(setTopUsed).catch(() => {});
    getAllPictograms().then(setAllPictos).catch(() => {});
    getContext().then(setContext).catch(() => {});
  }, []);

  // ── Usuário seleciona um pictograma ─────────────────────────
  async function handleSelect(item) {
    await registerUsage(item.name, previous?.name ?? null);
    setSentence(prev => [...prev, item]);
    setPrevious(item);
    setFeedback(`✅  "${item.name}" selecionado`);
    setTimeout(() => setFeedback(''), 2000);
    // Atualiza histórico e recomendações
    getTopUsed().then(setTopUsed).catch(() => {});
    fetchRecommendations();
  }

  function clearSentence() {
    setSentence([]);
    setPrevious(null);
    setQuery('');
    setCategory('');
    setFeedback('');
  }

  // ── Cadastrar novo pictograma ────────────────────────────────
  async function handleCreate(e) {
    e.preventDefault();
    if (!newPicto.name.trim()) return;
    try {
      await createPictogram(newPicto);
      setFeedback(`✅  Pictograma "${newPicto.name}" criado!`);
      setNewPicto({ name: '', category: 'Alimentação', emoji: '🖼️' });
      getAllPictograms().then(setAllPictos);
    } catch { setFeedback('Erro ao criar pictograma.'); }
    setTimeout(() => setFeedback(''), 3000);
  }

  async function handleDelete(id, name) {
    await deletePictogram(id);
    setFeedback(`🗑️  "${name}" removido.`);
    getAllPictograms().then(setAllPictos);
    setTimeout(() => setFeedback(''), 2000);
  }

  // ── Render ───────────────────────────────────────────────────
  return (
    <div className="app">
      {/* ── Header ── */}
      <header className="header">
        <div className="header-brand">
          <span className="header-logo">🧠</span>
          <div>
            <h1>CAA Smart Assistant</h1>
            <p>Sistema Inteligente de Comunicação Aumentativa</p>
          </div>
        </div>
        {context && (
          <div className="header-context">
            <span>⏰ {context.hour}h</span>
            <span className="ctx-label">Contexto ativo</span>
          </div>
        )}
      </header>

      {/* ── Frase montada ── */}
      {sentence.length > 0 && (
        <section className="sentence-bar">
          <div className="sentence-chips">
            {sentence.map((p, i) => (
              <span key={i} className="sentence-chip">{p.emoji} {p.name}</span>
            ))}
          </div>
          <button className="btn-clear" onClick={clearSentence}>✕ Limpar</button>
        </section>
      )}

      {/* ── Feedback toast ── */}
      {feedback && <div className="toast">{feedback}</div>}

      {/* ── Tabs ── */}
      <nav className="tabs">
        {[
          { id: 'recomendar', label: '💡 Recomendações' },
          { id: 'historico',  label: '📊 Histórico' },
          { id: 'cadastrar',  label: '➕ Cadastrar' },
        ].map(t => (
          <button
            key={t.id}
            className={`tab ${tab === t.id ? 'tab--active' : ''}`}
            onClick={() => setTab(t.id)}
          >
            {t.label}
          </button>
        ))}
      </nav>

      <main className="main">

        {/* ────────────── TAB: RECOMENDAÇÕES ────────────── */}
        {tab === 'recomendar' && (
          <>
            {/* Filtros */}
            <div className="filters">
              <select
                className="filter-select"
                value={category}
                onChange={e => setCategory(e.target.value)}
              >
                <option value="">Todas as categorias</option>
                {CATEGORIES.filter(Boolean).map(c => (
                  <option key={c} value={c}>{c}</option>
                ))}
              </select>
              <input
                className="filter-input"
                type="text"
                placeholder="🔍  Buscar pictograma..."
                value={query}
                onChange={e => setQuery(e.target.value)}
              />
              {previous && (
                <div className="previous-badge">
                  Anterior: {previous.emoji} <strong>{previous.name}</strong>
                </div>
              )}
            </div>

            {/* Grid de recomendações */}
            <div className="section-label">
              Sugestões do Sistema
              <span className="algo-badge">Greedy Best-First + Naive Bayes</span>
            </div>

            {loading ? (
              <div className="loading">⏳ Calculando recomendações…</div>
            ) : recommendations.length === 0 ? (
              <div className="empty">Nenhum pictograma encontrado.</div>
            ) : (
              <div className="picto-grid">
                {recommendations.map((item, i) => (
                  <div key={item.id} className="picto-wrapper">
                    <PictoCard
                      item={item}
                      onClick={handleSelect}
                      showScore
                    />
                    <RelevanceBar score={item.score} max={100} />
                    <span className="rank-label">#{i + 1} — h(n): {item.score}</span>
                  </div>
                ))}
              </div>
            )}

            {/* Painel de contexto */}
            {context && (
              <details className="context-panel">
                <summary>🔍 Pesos contextuais (ContextAgent)</summary>
                <div className="context-grid">
                  {Object.entries(context.categoryWeights).map(([cat, w]) => (
                    <div key={cat} className="context-row">
                      <span>{cat}</span>
                      <div className="bar-wrap-sm">
                        <div className="bar-fill" style={{ width: `${w * 100}%`, background: '#6366f1' }} />
                      </div>
                      <span>{(w * 100).toFixed(0)}%</span>
                    </div>
                  ))}
                </div>
              </details>
            )}
          </>
        )}

        {/* ────────────── TAB: HISTÓRICO ────────────── */}
        {tab === 'historico' && (
          <>
            <div className="section-label">Ranking por frequência de uso</div>
            {topUsed.length === 0 ? (
              <div className="empty">Nenhum pictograma utilizado ainda.</div>
            ) : (
              <table className="history-table">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Pictograma</th>
                    <th>Categoria</th>
                    <th>Usos</th>
                    <th>Relevância</th>
                  </tr>
                </thead>
                <tbody>
                  {topUsed.slice(0, 15).map((p, i) => (
                    <tr key={p.id}>
                      <td className="rank">{i + 1}</td>
                      <td>
                        <span className="emoji-sm">{p.emoji}</span> {p.name}
                      </td>
                      <td><span className="cat-badge">{p.category}</span></td>
                      <td><strong>{p.usageCount}</strong></td>
                      <td style={{ width: 120 }}>
                        <RelevanceBar score={p.usageCount} max={topUsed[0]?.usageCount || 1} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </>
        )}

        {/* ────────────── TAB: CADASTRAR ────────────── */}
        {tab === 'cadastrar' && (
          <>
            <div className="section-label">Cadastrar novo pictograma</div>
            <form className="create-form" onSubmit={handleCreate}>
              <input
                className="filter-input"
                placeholder="Nome do pictograma"
                value={newPicto.name}
                onChange={e => setNewPicto({ ...newPicto, name: e.target.value })}
                required
              />
              <select
                className="filter-select"
                value={newPicto.category}
                onChange={e => setNewPicto({ ...newPicto, category: e.target.value })}
              >
                {CATEGORIES.filter(Boolean).map(c => (
                  <option key={c} value={c}>{c}</option>
                ))}
              </select>
              <input
                className="filter-input"
                placeholder="Emoji (ex: 🍕)"
                value={newPicto.emoji}
                onChange={e => setNewPicto({ ...newPicto, emoji: e.target.value })}
              />
              <button className="btn-primary" type="submit">Cadastrar</button>
            </form>

            <div className="section-label" style={{ marginTop: 32 }}>
              Pictogramas cadastrados ({allPictos.length})
            </div>
            <div className="all-pictos-list">
              {allPictos.map(p => (
                <div key={p.id} className="all-picto-row">
                  <span className="emoji-sm">{p.emoji}</span>
                  <span>{p.name}</span>
                  <span className="cat-badge">{p.category}</span>
                  <button
                    className="btn-delete"
                    onClick={() => handleDelete(p.id, p.name)}
                  >
                    🗑️
                  </button>
                </div>
              ))}
            </div>
          </>
        )}
      </main>

      <footer className="footer">
        CAA Smart Assistant v0.1 · Greedy Best-First Search + Naive Bayes · Spring Boot + React
      </footer>
    </div>
  );
}
