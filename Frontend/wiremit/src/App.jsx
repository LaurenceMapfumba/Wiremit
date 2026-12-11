import { useCallback, useEffect, useMemo, useState } from 'react'
import './App.css'

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? ''

const money = (value) =>
  new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 2,
  }).format(Number(value ?? 0))

const initials = (value = '') =>
  value
    .split(/[\s@._-]+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0].toUpperCase())
    .join('')

const displayAmount = (transfer) => transfer.amountUsd ?? transfer.amount
const displayFee = (transfer) => transfer.feeUsd ?? transfer.fee
const displayTotal = (transfer) => transfer.totalUsd ?? transfer.total

function Icon({ name, size = 20 }) {
  const paths = {
    home: <><path d="m3 10 9-7 9 7" /><path d="M5 9v11h14V9M9 20v-6h6v6" /></>,
    send: <><path d="m22 2-7 20-4-9-9-4Z" /><path d="M22 2 11 13" /></>,
    users: <><path d="M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" /><circle cx="10" cy="7" r="4" /><path d="M20 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" /></>,
    receipt: <><path d="M4 3h16v18l-4-2-4 2-4-2-4 2z" /><path d="M8 8h8M8 12h8M8 16h4" /></>,
    plus: <><path d="M12 5v14M5 12h14" /></>,
    arrow: <><path d="M7 17 17 7M7 7h10v10" /></>,
    logout: <><path d="M10 17l5-5-5-5M15 12H3" /><path d="M12 3h7a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-7" /></>,
    shield: <><path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11" /><path d="m9 12 2 2 4-4" /></>,
    search: <><circle cx="11" cy="11" r="7" /><path d="m20 20-4-4" /></>,
  }
  return (
    <svg
      aria-hidden="true"
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.8"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      {paths[name]}
    </svg>
  )
}

async function request(path, credentials, options = {}) {
  const headers = new Headers(options.headers)
  if (credentials) {
    const encoded = btoa(
      Array.from(
        new TextEncoder().encode(`${credentials.username}:${credentials.password}`),
        (byte) => String.fromCharCode(byte),
      ).join(''),
    )
    headers.set('Authorization', `Basic ${encoded}`)
  }
  if (options.body) headers.set('Content-Type', 'application/json')

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers })
  const body = response.status === 204 ? null : await response.json().catch(() => null)
  if (!response.ok) {
    const message =
      body?.message ??
      body?.detail ??
      (response.status === 401
        ? 'Those credentials were not accepted.'
        : `Request failed (${response.status}).`)
    throw new Error(message)
  }
  return body
}

function Brand({ compact = false }) {
  return (
    <div className={`brand ${compact ? 'brand-compact' : ''}`}>
      <span className="brand-mark" aria-hidden="true">
        <span />
        <span />
      </span>
      <span className="brand-word">wiremit<span>.</span></span>
    </div>
  )
}

function Login({ onLogin }) {
  const [role, setRole] = useState('customer')
  const [username, setUsername] = useState('customer1')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    const credentials = { username: username.trim(), password }
    try {
      await request(role === 'admin' ? '/api/admin/customers' : '/api/recipients', credentials)
      onLogin({ ...credentials, role })
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="login-page">
      <div className="login-top"><Brand /><span className="secure-label"><Icon name="shield" size={16} /> Secure transfer workspace</span></div>
      <section className="login-card">
        <div className="login-intro">
          <div className="eyebrow">MONEY, MOVING FORWARD</div>
          <h1>Good money<br /><span>moves with you.</span></h1>
          <p>Send with confidence. Keep every detail in reach.</p>
          <div className="login-visual">
            <div className="visual-orbit orbit-one" />
            <div className="visual-orbit orbit-two" />
            <div className="visual-center"><Brand compact /></div>
            <div className="visual-chip chip-a">USD <strong>→</strong></div>
            <div className="visual-chip chip-b"><span className="status-dot" /> Protected</div>
          </div>
          <div className="login-footnote"><span className="status-dot" /> Encrypted connection · Private by design</div>
        </div>
        <div className="login-form-wrap">
          <div className="form-heading">
            <div className="eyebrow">WELCOME BACK</div>
            <h2>Sign in to Wiremit</h2>
            <p>Use your API credentials to open your workspace.</p>
          </div>
          <div className="role-switch" aria-label="Account type">
            <button type="button" className={role === 'customer' ? 'selected' : ''} onClick={() => { setRole('customer'); setUsername('customer1'); setError('') }}>
              Customer
            </button>
            <button type="button" className={role === 'admin' ? 'selected' : ''} onClick={() => { setRole('admin'); setUsername('admin'); setError('') }}>
              Admin
            </button>
          </div>
          <form onSubmit={submit} className="login-form">
            <label htmlFor="username">Username</label>
            <input id="username" autoComplete="username" value={username} onChange={(event) => setUsername(event.target.value)} required />
            <label htmlFor="password">Password</label>
            <input id="password" type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
            {error && <div className="alert alert-error" role="alert">{error}</div>}
            <button className="button button-primary login-submit" disabled={busy}>
              {busy ? 'Connecting…' : 'Continue'} <Icon name="arrow" size={17} />
            </button>
          </form>
          <p className="login-note">Credentials are only kept in this tab and are never saved.</p>
        </div>
      </section>
      <footer className="login-footer"><span>© 2026 Wiremit</span><span>Move money, simply.</span></footer>
    </main>
  )
}

function App() {
  const [session, setSession] = useState(null)
  const [activePage, setActivePage] = useState('overview')
  const [customers, setCustomers] = useState([])
  const [customerId, setCustomerId] = useState('')
  const [recipients, setRecipients] = useState([])
  const [transfers, setTransfers] = useState([])
  const [health, setHealth] = useState('checking')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [recipientForm, setRecipientForm] = useState({ displayName: '', destinationRef: '' })
  const [transferForm, setTransferForm] = useState({ recipientId: '', amount: '' })
  const [saving, setSaving] = useState(false)
  const [statusFilter, setStatusFilter] = useState('ALL')

  const isAdmin = session?.role === 'admin'
  const selectedCustomer = customers.find((customer) => String(customer.id) === String(customerId))

  const refresh = useCallback(async (auth, selectedId = '') => {
    if (!auth) return
    setLoading(true)
    setError('')
    try {
      if (auth.role === 'admin') {
        const customerList = await request('/api/admin/customers', auth)
        setCustomers(customerList)
        const id = selectedId || String(customerList[0]?.id ?? '')
        setCustomerId(id)
        if (id) {
          const [recipientList, transferList] = await Promise.all([
            request(`/api/admin/customers/${id}/recipients`, auth),
            request(`/api/admin/customers/${id}/transfers`, auth),
          ])
          setRecipients(recipientList)
          setTransfers(transferList)
        } else {
          setRecipients([])
          setTransfers([])
        }
      } else {
        const [recipientList, transferList] = await Promise.all([
          request('/api/recipients', auth),
          request('/api/transfers', auth),
        ])
        setRecipients(recipientList)
        setTransfers(transferList)
      }
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    let active = true
    fetch(`${API_BASE}/health`)
      .then((response) => response.ok ? response.json() : Promise.reject(new Error('offline')))
      .then(() => active && setHealth('online'))
      .catch(() => active && setHealth('offline'))
    return () => { active = false }
  }, [])

  const totals = useMemo(() => ({
    volume: transfers.reduce((sum, transfer) => sum + Number(displayAmount(transfer) ?? 0), 0),
    pending: transfers.filter((transfer) => transfer.status === 'PENDING').length,
    completed: transfers.filter((transfer) => transfer.status === 'PAID').length,
  }), [transfers])

  async function saveRecipient(event) {
    event.preventDefault()
    setSaving(true)
    setError('')
    setSuccess('')
    const path = isAdmin
      ? `/api/admin/customers/${customerId}/recipients`
      : '/api/recipients'
    try {
      await request(path, session, { method: 'POST', body: JSON.stringify(recipientForm) })
      setRecipientForm({ displayName: '', destinationRef: '' })
      setSuccess('Recipient saved successfully.')
      await refresh(session, customerId)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  async function sendTransfer(event) {
    event.preventDefault()
    setSaving(true)
    setError('')
    setSuccess('')
    const path = isAdmin
      ? `/api/admin/customers/${customerId}/transfers`
      : '/api/transfers'
    const body = isAdmin
      ? { recipientId: Number(transferForm.recipientId), amountUsd: Number(transferForm.amount) }
      : { recipientId: Number(transferForm.recipientId), amountUsd: Number(transferForm.amount) }
    try {
      const created = await request(path, session, { method: 'POST', body: JSON.stringify(body) })
      setTransferForm({ recipientId: '', amount: '' })
      setSuccess(`Transfer created · ${money(displayTotal(created))}`)
      setActivePage('transfers')
      await refresh(session, customerId)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  async function cancelTransfer(transferId) {
    setError('')
    setSuccess('')
    try {
      await request(`/transfers/${transferId}/cancel`, session, { method: 'PATCH' })
      setSuccess('Transfer cancelled.')
      await refresh(session, customerId)
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  if (!session) {
    return (
      <Login onLogin={(auth) => {
        setSession(auth)
        setActivePage('overview')
        setError('')
        refresh(auth)
      }} />
    )
  }

  const navigation = isAdmin
    ? [
        { id: 'overview', label: 'Overview', icon: 'home' },
        { id: 'customers', label: 'Customers', icon: 'users' },
        { id: 'recipients', label: 'Recipients', icon: 'users' },
        { id: 'transfers', label: 'Transfers', icon: 'receipt' },
        { id: 'send', label: 'New transfer', icon: 'send' },
      ]
    : [
        { id: 'overview', label: 'Overview', icon: 'home' },
        { id: 'recipients', label: 'Recipients', icon: 'users' },
        { id: 'transfers', label: 'Transfers', icon: 'receipt' },
        { id: 'send', label: 'Send money', icon: 'send' },
      ]

  const pageTitle = navigation.find((item) => item.id === activePage)?.label ?? 'Overview'
  const filteredTransfers = statusFilter === 'ALL'
    ? transfers
    : transfers.filter((transfer) => transfer.status === statusFilter)

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Brand />
        <div className="workspace-label">WORKSPACE</div>
        {isAdmin && (
          <div className="account-mode"><span className="mode-icon"><Icon name="shield" size={16} /></span><span><strong>Admin console</strong><small>Full access</small></span></div>
        )}
        <nav className="side-nav" aria-label="Main navigation">
          {navigation.map((item) => (
            <button key={item.id} className={`nav-item ${activePage === item.id ? 'active' : ''}`} onClick={() => { setActivePage(item.id); setError(''); setSuccess('') }}>
              <Icon name={item.icon} size={19} /><span>{item.label}</span>
              {item.id === 'transfers' && transfers.length > 0 && <span className="nav-count">{transfers.length}</span>}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className={`connection ${health}`}><span className="status-dot" /><span>API {health === 'checking' ? 'checking' : health}</span></div>
          <div className="profile">
            <div className="avatar">{initials(session.username)}</div>
            <div className="profile-info"><strong>{session.username}</strong><span>{isAdmin ? 'Administrator' : 'Customer account'}</span></div>
            <button className="icon-button logout-button" aria-label="Sign out" title="Sign out" onClick={() => { setSession(null); setCustomers([]); setRecipients([]); setTransfers([]) }}><Icon name="logout" size={18} /></button>
          </div>
        </div>
      </aside>

      <main className="main-panel">
        <header className="topbar">
          <div className="breadcrumb"><span>Wiremit</span><span className="crumb-slash">/</span><strong>{pageTitle}</strong></div>
          <div className="topbar-right">
            {isAdmin && (
              <label className="customer-picker">
                <span>Viewing customer</span>
                <select value={customerId} onChange={(event) => { setCustomerId(event.target.value); refresh(session, event.target.value) }}>
                  {customers.map((customer) => <option key={customer.id} value={customer.id}>{customer.displayName} · #{customer.id}</option>)}
                </select>
              </label>
            )}
            <button className="icon-button refresh-button" aria-label="Refresh data" title="Refresh data" onClick={() => refresh(session, customerId)}><span className={loading ? 'spinning' : ''}>↻</span></button>
            <button
              className="top-avatar top-logout"
              type="button"
              aria-label="Sign out"
              title="Sign out"
              onClick={() => { setSession(null); setCustomers([]); setRecipients([]); setTransfers([]) }}
            >
              {initials(session.username)}
            </button>
          </div>
        </header>

        <div className="content">
          <div className="page-heading">
            <div><div className="eyebrow">{isAdmin ? 'WIREMIT ADMIN' : 'YOUR ACCOUNT'}</div><h1>{activePage === 'overview' ? `Welcome${isAdmin ? ' back' : ''}, ${isAdmin ? 'Admin' : session.username}` : pageTitle}</h1><p>{activePage === 'overview' ? 'Here’s what’s happening with your money today.' : pageDescription(activePage, isAdmin)}</p></div>
            {activePage === 'overview' && <button className="button button-primary" onClick={() => setActivePage('send')}><Icon name="plus" size={17} /> New transfer</button>}
          </div>

          {error && <div className="alert alert-error" role="alert"><span>{error}</span><button aria-label="Dismiss error" onClick={() => setError('')}>×</button></div>}
          {success && <div className="alert alert-success" role="status"><span>{success}</span><button aria-label="Dismiss message" onClick={() => setSuccess('')}>×</button></div>}
          {loading && <div className="loading-line"><span /> Syncing your workspace…</div>}

          {activePage === 'overview' && (
            <>
              {isAdmin && <div className="admin-note"><Icon name="shield" size={17} /><span>You’re viewing data for <strong>{selectedCustomer?.displayName ?? 'the selected customer'}</strong>.</span></div>}
              <section className="stats-grid">
                <StatCard label={isAdmin ? 'Customer transfers' : 'Total transfers'} value={transfers.length} caption="All time" tone="blue" icon="receipt" />
                <StatCard label="Transfer volume" value={money(totals.volume)} caption="Across all transfers" tone="green" icon="arrow" />
                <StatCard label="Pending" value={totals.pending} caption="Awaiting completion" tone="amber" icon="send" />
                <StatCard label="Saved recipients" value={recipients.length} caption="Ready when you are" tone="violet" icon="users" />
              </section>
              <section className="panel recent-panel">
                <div className="panel-heading"><div><h2>Recent transfers</h2><p>Your latest activity at a glance</p></div><button className="text-button" onClick={() => setActivePage('transfers')}>View all <Icon name="arrow" size={15} /></button></div>
                <TransferTable transfers={transfers.slice(0, 5)} isAdmin={isAdmin} onCancel={cancelTransfer} />
              </section>
              <div className="quick-grid">
                <button className="quick-card" onClick={() => setActivePage('send')}><span className="quick-icon quick-green"><Icon name="send" /></span><span><strong>Send money</strong><small>Start a new transfer</small></span><Icon name="arrow" size={17} /></button>
                <button className="quick-card" onClick={() => setActivePage('recipients')}><span className="quick-icon quick-purple"><Icon name="users" /></span><span><strong>Manage recipients</strong><small>{recipients.length} saved recipient{recipients.length === 1 ? '' : 's'}</small></span><Icon name="arrow" size={17} /></button>
              </div>
            </>
          )}

          {activePage === 'customers' && isAdmin && (
            <section className="panel">
              <div className="panel-heading"><div><h2>Customer directory</h2><p>Select a customer to inspect their activity.</p></div><span className="count-pill">{customers.length} customers</span></div>
              <div className="customer-list">
                {customers.map((customer) => <button key={customer.id} className={`customer-row ${String(customer.id) === String(customerId) ? 'selected' : ''}`} onClick={() => { setCustomerId(String(customer.id)); setActivePage('overview') }}><span className="avatar customer-avatar">{initials(customer.displayName)}</span><span className="customer-name"><strong>{customer.displayName}</strong><small>@{customer.username}</small></span><span className="customer-id">ID #{customer.id}</span><Icon name="arrow" size={17} /></button>)}
                {customers.length === 0 && <EmptyState title="No customers found" detail="The customer directory is empty." />}
              </div>
            </section>
          )}

          {activePage === 'recipients' && (
            <div className="split-layout">
              <section className="panel list-panel">
                <div className="panel-heading"><div><h2>Saved recipients</h2><p>Trusted people and destinations</p></div><span className="count-pill">{recipients.length}</span></div>
                <div className="recipient-list">
                  {recipients.map((recipient) => <RecipientRow key={recipient.id} recipient={recipient} />)}
                  {recipients.length === 0 && <EmptyState title="No recipients yet" detail="Add someone to make your first transfer." />}
                </div>
              </section>
              <section className="panel form-panel">
                <div className="panel-heading"><div><h2>Add a recipient</h2><p>Save a destination for faster transfers.</p></div><span className="form-badge"><Icon name="plus" size={16} /></span></div>
                <form className="stack-form" onSubmit={saveRecipient}>
                  <label>Recipient name<input value={recipientForm.displayName} onChange={(event) => setRecipientForm({ ...recipientForm, displayName: event.target.value })} maxLength="100" placeholder="e.g. Alex Morgan" required /></label>
                  <label>Destination reference<input value={recipientForm.destinationRef} onChange={(event) => setRecipientForm({ ...recipientForm, destinationRef: event.target.value })} maxLength="200" placeholder="Account or provider reference" required /></label>
                  <button className="button button-primary" disabled={saving}>{saving ? 'Saving…' : 'Save recipient'} <Icon name="arrow" size={16} /></button>
                </form>
              </section>
            </div>
          )}

          {activePage === 'send' && (
            <div className="send-layout">
              <section className="panel form-panel send-form-panel">
                <div className="panel-heading"><div><h2>Transfer details</h2><p>Choose a recipient and enter an amount.</p></div><span className="form-badge"><Icon name="send" size={16} /></span></div>
                {recipients.length === 0 ? <div className="empty-callout"><span className="quick-icon quick-purple"><Icon name="users" /></span><div><strong>Add a recipient first</strong><p>You’ll need a saved recipient before you can send money.</p><button className="text-button" onClick={() => setActivePage('recipients')}>Go to recipients <Icon name="arrow" size={15} /></button></div></div> : (
                  <form className="stack-form" onSubmit={sendTransfer}>
                    <label>Send to<select value={transferForm.recipientId} onChange={(event) => setTransferForm({ ...transferForm, recipientId: event.target.value })} required><option value="">Select a recipient</option>{recipients.map((recipient) => <option key={recipient.id} value={recipient.id}>{recipient.displayName} · {recipient.destinationRef}</option>)}</select></label>
                    <label>Amount in USD<div className="amount-input"><span>$</span><input type="number" min="10" max="1000" step="0.01" value={transferForm.amount} onChange={(event) => setTransferForm({ ...transferForm, amount: event.target.value })} placeholder="0.00" required /></div><small>Send between $10.00 and $1,000.00 per transfer.</small></label>
                    <div className="fee-note"><span>Transfer fee</span><strong>{transferForm.amount ? money(Math.max(2, Number(transferForm.amount) * 0.03)) : 'Calculated at checkout'}</strong><small>3% of amount · $2.00 minimum</small></div>
                    <button className="button button-primary" disabled={saving}>{saving ? 'Sending…' : 'Review and send'} <Icon name="arrow" size={16} /></button>
                  </form>
                )}
              </section>
              <aside className="transfer-aside">
                <div className="aside-card aside-dark"><span className="aside-label">A LITTLE MORE PEACE OF MIND</span><span className="aside-shield"><Icon name="shield" size={22} /></span><h3>Every transfer,<br />with clarity.</h3><p>Review your recipient and amount before confirming. Transfers are recorded securely.</p><div className="aside-rule" /><div className="aside-feature"><span className="status-dot" /> Transparent fees</div><div className="aside-feature"><span className="status-dot" /> Clear status tracking</div></div>
              </aside>
            </div>
          )}

          {activePage === 'transfers' && (
            <section className="panel recent-panel">
              <div className="panel-heading"><div><h2>Transfer history</h2><p>{isAdmin ? `Activity for ${selectedCustomer?.displayName ?? 'selected customer'}` : 'A record of your recent activity'}</p></div><label className="filter-select"><Icon name="search" size={16} /><select value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}><option value="ALL">All statuses</option><option value="PENDING">Pending</option><option value="PAID">Paid</option><option value="FAILED">Failed</option><option value="CANCELLED">Cancelled</option></select></label></div>
              <TransferTable transfers={filteredTransfers} isAdmin={isAdmin} onCancel={cancelTransfer} />
            </section>
          )}

          <footer className="content-footer"><span>Wiremit · Move money, simply.</span><span><i className={`status-dot ${health === 'offline' ? 'offline' : ''}`} /> {health === 'online' ? 'All systems operational' : health === 'checking' ? 'Checking connection' : 'API unavailable'}</span></footer>
        </div>
      </main>
    </div>
  )
}

function pageDescription(page, isAdmin) {
  const descriptions = {
    customers: 'Browse accounts and choose who you’re managing.',
    recipients: isAdmin ? 'Manage saved destinations for your selected customer.' : 'Keep the people and destinations you send to close.',
    transfers: 'Track amounts, fees, and transfer status.',
    send: isAdmin ? 'Create a transfer for the selected customer.' : 'A few details, then your money is on its way.',
  }
  return descriptions[page] ?? ''
}

function StatCard({ label, value, caption, tone, icon }) {
  return <article className="stat-card"><div className={`stat-icon ${tone}`}><Icon name={icon} size={19} /></div><div className="stat-label">{label}</div><div className="stat-value">{value}</div><div className="stat-caption">{caption}</div></article>
}

function TransferTable({ transfers, isAdmin, onCancel }) {
  if (!transfers.length) return <EmptyState title="Nothing here yet" detail="Your transfers will appear here once you get started." />
  return (
    <div className="table-scroll"><table className="transfer-table"><thead><tr><th>Transfer</th>{isAdmin && <th>Customer</th>}<th>Amount</th><th>Fee</th><th>Total</th><th>Status</th><th>Date</th>{isAdmin && <th />}</tr></thead><tbody>
      {transfers.map((transfer) => <tr key={transfer.id}><td><span className="transfer-ref">TR-{String(transfer.id).padStart(5, '0')}</span><small>To recipient #{transfer.recipientId}</small></td>{isAdmin && <td>Customer #{transfer.customerId}</td>}<td className="amount-cell">{money(displayAmount(transfer))}</td><td>{money(displayFee(transfer))}</td><td className="amount-cell">{money(displayTotal(transfer))}</td><td><Status status={transfer.status} /></td><td className="date-cell">{new Date(transfer.createdAt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })}</td>{isAdmin && <td>{transfer.status === 'PENDING' && <button className="cancel-button" onClick={() => onCancel(transfer.id)}>Cancel</button>}</td>}</tr>)}
    </tbody></table></div>
  )
}

function RecipientRow({ recipient }) {
  return <div className="recipient-row"><span className="recipient-avatar">{initials(recipient.displayName)}</span><span className="recipient-name"><strong>{recipient.displayName}</strong><small>{recipient.destinationRef}</small></span><span className="recipient-tag">Saved</span></div>
}

function Status({ status }) {
  return <span className={`status-badge ${(status ?? '').toLowerCase()}`}><i />{status?.toLowerCase() ?? 'unknown'}</span>
}

function EmptyState({ title, detail }) {
  return <div className="empty-state"><span className="empty-icon"><Icon name="receipt" size={21} /></span><strong>{title}</strong><p>{detail}</p></div>
}

export default App
