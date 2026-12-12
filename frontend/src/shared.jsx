import React, { useEffect, useRef, useState } from "react";
import { createSubmissionGate } from "./submission";
import { api } from "./api";
import { kinds, statuses, money, listingSize } from "./format";
export { kinds, statuses, money };

export const go = (path) => {
  window.location.hash = path;
};

export function useSingleSubmission() {
  const gate = useRef(null);
  if (!gate.current) gate.current = createSubmissionGate();
  const [busy, setBusy] = useState(false);
  const run = (task) =>
    gate.current(async () => {
      setBusy(true);
      try {
        await task();
      } finally {
        setBusy(false);
      }
    });
  return { busy, run };
}
export function useLoad(path, initial = null) {
  const [data, setData] = useState(initial),
    [error, setError] = useState(""),
    [loading, setLoading] = useState(true),
    [version, setVersion] = useState(0);
  useEffect(() => {
    let active = true;
    setLoading(true);
    api(path)
      .then((d) => {
        if (active) {
          setData(d);
          setError("");
        }
      })
      .catch((e) => {
        if (active) setError(e.message);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [path, version]);
  return { data, error, loading, reload: () => setVersion((v) => v + 1) };
}
export function Alert({ error, onRetry }) {
  return error ? (
    <p className="alert" role="alert">
      {error}
      {onRetry && (
        <button type="button" className="small" onClick={onRetry}>
          Thử lại
        </button>
      )}
    </p>
  ) : null;
}
export function Action({
  children,
  run,
  reload,
  danger = false,
  confirmText = "Bạn có chắc chắn muốn thực hiện?",
  successText = "",
}) {
  const [error, setError] = useState(""),
    [done, setDone] = useState(""),
    [busy, setBusy] = useState(false);
  const click = async () => {
    if (danger && !confirm(confirmText)) return;
    setBusy(true);
    setDone("");
    try {
      await run();
      setError("");
      setDone(successText);
      reload?.();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };
  return (
    <span>
      <button
        type="button"
        className={danger ? "secondary" : "small"}
        disabled={busy}
        onClick={click}
      >
        {busy ? "Đang xử lý…" : children}
      </button>
      <Alert error={error} />
      {done && (
        <p className="success" role="status">
          {done}
        </p>
      )}
    </span>
  );
}
export function Card({ item, privatePhoto = false, children }) {
  return (
    <article className="card">
      {item.photoId ? (
        <img
          src={`/${privatePhoto ? "private-photos" : "photos"}/${item.photoId}`}
          alt={`Ảnh ${item.title}`}
          loading="lazy"
        />
      ) : (
        <div className="no-image">Chưa có ảnh</div>
      )}
      <div className="card-body">
        <span className="tag">{kinds[item.category] || "Nhà cho thuê"}</span>
        <h3>
          {item.status && item.status !== "AVAILABLE" ? (
            item.title
          ) : (
            <a href={`#/nha/${item.id}`}>{item.title}</a>
          )}
        </h3>
        <p>{item.district}</p>
        <p className="price">{money(item.monthlyRent)} đ / tháng</p>
        <p>
          {listingSize(item.area, item.bedrooms)}
        </p>
        {item.status && item.status !== "AVAILABLE" && (
          <p>{statuses[item.status] || item.status}</p>
        )}
        {children}
      </div>
    </article>
  );
}
