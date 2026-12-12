import React, { useEffect, useRef, useState } from "react";
import { createSubmissionGate } from "./submission";
import { api } from "./api";

export const kinds = {
  ROOM: "Phòng trọ",
  APARTMENT: "Căn hộ",
  HOUSE: "Nhà nguyên căn",
  OTHER: "Khác",
};
export const statuses = {
  AVAILABLE: "Đang hiển thị",
  PENDING: "Đang chờ",
  REJECTED: "Bị từ chối",
  ARCHIVED: "Đã ẩn",
  CONFIRMED: "Đã xác nhận",
  DECLINED: "Đã từ chối",
  CANCELLED: "Đã hủy",
  EXPIRED: "Hết hạn",
};
export const money = (n) => new Intl.NumberFormat("vi-VN").format(n || 0);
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
export function Alert({ error }) {
  return error ? (
    <p className="alert" role="alert">
      {error}
    </p>
  ) : null;
}
export function Action({ children, run, reload, danger = false }) {
  const [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  const click = async () => {
    if (danger && !confirm("Bạn có chắc chắn muốn thực hiện?")) return;
    setBusy(true);
    try {
      await run();
      setError("");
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
          {item.area} m² · {item.bedrooms} phòng ngủ
        </p>
        {item.status && item.status !== "AVAILABLE" && (
          <p>{statuses[item.status] || item.status}</p>
        )}
        {children}
      </div>
    </article>
  );
}
