import React, { useEffect, useState } from "react";
import { api, login } from "../api";
import {
  kinds,
  statuses,
  money,
  go,
  useLoad,
  useSingleSubmission,
  Alert,
  Action,
  Card,
} from "../shared";

export function Notifications() {
  const [page, setPage] = useState(0);
  const list = useLoad(`/api/v1/notifications?page=${page}`);
  return (
    <section className="narrow">
      <h1>Thông báo</h1>
      <Alert error={list.error} onRetry={list.reload} />
      {list.loading ? (
        <p>Đang tải…</p>
      ) : !list.data?.content?.length ? (
        <p className="empty">Chưa có thông báo.</p>
      ) : (
        list.data.content.map((n) => (
          <article className="panel" key={n.id}>
            <p>
              <strong>{n.readFlag ? "Đã đọc" : "Chưa đọc"}</strong> ·{" "}
              {n.createdAt?.replace("T", " ").slice(0, 16)}
            </p>
            <p>{n.message}</p>
            <Action
              reload={list.reload}
              run={() =>
                api(
                  `/api/v1/notifications/${n.id}/${n.readFlag ? "unread" : "read"}`,
                  { method: "POST" },
                )
              }
            >
              Đánh dấu {n.readFlag ? "chưa đọc" : "đã đọc"}
            </Action>
          </article>
        ))
      )}
      <div className="pagination">
        <button disabled={page === 0} onClick={() => setPage(page - 1)}>
          Trang trước
        </button>
        <button
          disabled={!list.data || list.data.last}
          onClick={() => setPage(page + 1)}
        >
          Trang sau
        </button>
      </div>
    </section>
  );
}
export function Profile({ user, setUser }) {
  const [form, setForm] = useState({
      name: user?.name || "",
      phone: user?.phone || "",
    }),
    [pw, setPw] = useState({
      currentPassword: "",
      newPassword: "",
      confirmPassword: "",
    }),
    [msg, setMsg] = useState(""),
    [error, setError] = useState("");
  useEffect(() => {
    if (user) setForm({ name: user.name || "", phone: user.phone || "" });
  }, [user]);
  const profileSubmit = useSingleSubmission();
  const passwordSubmit = useSingleSubmission();
  async function update(e) {
    e.preventDefault();
    await profileSubmit.run(async () => {
      try {
        setUser(await api("/api/v1/profile", { method: "PUT", body: form }));
        setMsg("Đã cập nhật hồ sơ.");
        setError("");
      } catch (x) {
        setError(x.message);
      }
    });
  }
  async function password(e) {
    e.preventDefault();
    await passwordSubmit.run(async () => {
      try {
        await api("/api/v1/profile/password", { method: "PUT", body: pw });
        setUser(null);
        go("/dang-nhap");
      } catch (x) {
        setError(x.message);
      }
    });
  }
  if (!user)
    return (
      <p>
        Vui lòng <a href="#/dang-nhap">đăng nhập</a>.
      </p>
    );
  return (
    <section className="narrow">
      <h1>Hồ sơ của tôi</h1>
      <Alert error={error} />
      {msg && <p className="success">{msg}</p>}
      <div className="panel">
        <p>Email: {user.email}</p>
        <form className="stack" onSubmit={update}>
          <label>
            Họ và tên
            <input
              required
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
            />
          </label>
          <label>
            Số điện thoại
            <input
              value={form.phone}
              onChange={(e) => setForm({ ...form, phone: e.target.value })}
            />
          </label>
          <button disabled={profileSubmit.busy}>
            {profileSubmit.busy ? "Đang lưu…" : "Lưu hồ sơ"}
          </button>
        </form>
      </div>
      <div className="panel">
        <h2>Đổi mật khẩu</h2>
        <form className="stack" onSubmit={password}>
          {[
            ["currentPassword", "Mật khẩu hiện tại"],
            ["newPassword", "Mật khẩu mới"],
            ["confirmPassword", "Xác nhận mật khẩu"],
          ].map(([k, label]) => (
            <label key={k}>
              {label}
              <input
                type="password"
                required
                value={pw[k]}
                onChange={(e) => setPw({ ...pw, [k]: e.target.value })}
              />
            </label>
          ))}
          <button disabled={passwordSubmit.busy}>
            {passwordSubmit.busy ? "Đang lưu…" : "Đổi mật khẩu"}
          </button>
        </form>
      </div>
    </section>
  );
}
