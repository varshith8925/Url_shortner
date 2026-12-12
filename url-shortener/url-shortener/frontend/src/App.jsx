import { useState } from "react";

function splitShortUrl(shortUrl) {
  const i = shortUrl.lastIndexOf("/") + 1;
  return { host: shortUrl.slice(0, i), code: shortUrl.slice(i) };
}

export default function App() {
  const [url, setUrl] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState(null);
  const [copied, setCopied] = useState(false);
  const [history, setHistory] = useState([]);

  async function submit(e) {
    e.preventDefault();
    setError("");
    setCopied(false);
    setLoading(true);
    try {
      const res = await fetch("/api/shorten", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ url }),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.message || "Something went wrong. Try again.");
      setResult(data);
      setHistory((h) => [data, ...h.filter((x) => x.code !== data.code)].slice(0, 5));
    } catch (err) {
      setResult(null);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function copy(text) {
    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      setError("Couldn't copy. Select the link and copy it manually.");
    }
  }

  const parts = result && splitShortUrl(result.shortUrl);

  return (
    <main className="page">
      <h1>Paste a long link. Get a short one.</h1>

      <form onSubmit={submit} className="form">
        <label htmlFor="url" className="sr-only">Long URL</label>
        <input
          id="url"
          type="url"
          placeholder="https://example.com/a/very/long/address?with=parameters"
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          required
          autoFocus
        />
        <button type="submit" disabled={loading}>
          {loading ? "Shortening…" : "Shorten link"}
        </button>
      </form>

      {error && <p className="error" role="alert">{error}</p>}

      {result && (
        <section className="result" aria-live="polite">
          <p className="short">
            <span className="host">{parts.host}</span>
            <span className="code">{parts.code}</span>
          </p>
          <p className="long" title={result.longUrl}>Goes to {result.longUrl}</p>
          <div className="actions">
            <button onClick={() => copy(result.shortUrl)}>{copied ? "Copied" : "Copy link"}</button>
            <a className="btn secondary" href={result.shortUrl} target="_blank" rel="noopener noreferrer">
              Open link
            </a>
          </div>
        </section>
      )}

      {history.length > 1 && (
        <section className="history">
          <h2>Recent in this session</h2>
          <ul>
            {history.slice(1).map((h) => (
              <li key={h.code}>
                <a href={h.shortUrl} target="_blank" rel="noopener noreferrer">{h.shortUrl}</a>
                <span title={h.longUrl}>{h.longUrl}</span>
              </li>
            ))}
          </ul>
        </section>
      )}
    </main>
  );
}
