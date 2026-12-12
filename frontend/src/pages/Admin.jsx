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

export function Admin() {
  const [page, setPage] = useState(0);
  const [accountQuery, setAccountQuery] = useState("size=10");
  const pending = useLoad("/api/v1/admin/listings", []),
    accounts = useLoad(`/api/v1/admin/accounts?${accountQuery}&page=${page}`);
  const stats = useLoad("/api/v1/admin/dashboard"),
    audit = useLoad("/api/v1/admin/audit?page=0");
  const [newUser, setNewUser] = useState({
      name: "",
      email: "",
      password: "",
      role: "TENANT",
    }),
    [error, setError] = useState("");
  const createSubmit = useSingleSubmission();
  async function create(e) {
    e.preventDefault();
    await createSubmit.run(async () => {
      try {
        await api("/api/v1/admin/accounts", { method: "POST", body: newUser });
        setNewUser({ name: "", email: "", password: "", role: "TENANT" });
        setError("");
        accounts.reload();
      } catch (x) {
        setError(x.message);
      }
    });
  }
  return (
    <section>
      <p className="eyebrow">QUẢN TRỊ</p>
      <h1>Duyệt tin</h1>
      {stats.data && (
        <div className="panel">
          <p>
            Tài khoản: {stats.data.accounts} · Tin hiển thị:{" "}
            {stats.data.available} · Tin đã ẩn: {stats.data.archived}
          </p>
          <p>
            Lịch chờ: {stats.data.pending} · Đã xác nhận: {stats.data.confirmed}{" "}
            · Đã từ chối: {stats.data.declined}
          </p>
          <div className="chart" aria-label="Biểu đồ lịch xem">
            {["pending", "confirmed", "declined", "cancelled", "expired"].map(
              (key) => (
                <p key={key}>
                  {
                    {
                      pending: "Đang chờ",
                      confirmed: "Đã xác nhận",
                      declined: "Đã từ chối",
                      cancelled: "Đã hủy",
                      expired: "Hết hạn",
                    }[key]
                  }{" "}
                  <progress
                    value={stats.data[key]}
                    max={Math.max(
                      1,
                      stats.data.pending +
                        stats.data.confirmed +
                        stats.data.declined +
                        stats.data.cancelled +
                        stats.data.expired,
                    )}
                  />{" "}
                  {stats.data[key]}
                </p>
              ),
            )}
          </div>
        </div>
      )}
      <Alert error={pending.error} onRetry={pending.reload} />
      {pending.loading ? (
        <p>Đang tải…</p>
      ) : !pending.data?.length ? (
        <p className="empty">Không có tin chờ duyệt.</p>
      ) : (
        <div className="grid">
          {pending.data.map((x) => (
            <Card key={x.id} item={x} privatePhoto>
              <p>{x.address}</p>
              <div className="actions">
                <Action
                  reload={pending.reload}
                  run={() =>
                    api(`/api/v1/admin/listings/${x.id}/approve`, {
                      method: "POST",
                    })
                  }
                >
                  Duyệt tin
                </Action>
                <Action
                  danger
                  confirmText="Từ chối tin này? Chủ nhà có thể sửa tin để gửi duyệt lại."
                  reload={pending.reload}
                  run={() =>
                    api(`/api/v1/admin/listings/${x.id}/reject`, {
                      method: "POST",
                    })
                  }
                >
                  Từ chối
                </Action>
              </div>
            </Card>
          ))}
        </div>
      )}
      <h2>Tài khoản</h2>
      <details className="panel">
        <summary>Tạo tài khoản</summary>
        <Alert error={error} />
        <form className="stack" onSubmit={create}>
          <label>
            Họ và tên
            <input
              required
              maxLength="120"
              value={newUser.name}
              onChange={(e) => setNewUser({ ...newUser, name: e.target.value })}
            />
          </label>
          <label>
            Email
            <input
              type="email"
              required
              value={newUser.email}
              onChange={(e) =>
                setNewUser({ ...newUser, email: e.target.value })
              }
            />
          </label>
          <label>
            Mật khẩu tạm
            <input
              type="password"
              required
              minLength="8"
              value={newUser.password}
              onChange={(e) =>
                setNewUser({ ...newUser, password: e.target.value })
              }
            />
          </label>
          <label>
            Vai trò
            <select
              value={newUser.role}
              onChange={(e) => setNewUser({ ...newUser, role: e.target.value })}
            >
              <option value="TENANT">Người thuê</option>
              <option value="LANDLORD">Chủ nhà</option>
              <option value="ADMIN">Admin</option>
            </select>
          </label>
          <button disabled={createSubmit.busy}>
            {createSubmit.busy ? "Đang tạo…" : "Tạo tài khoản"}
          </button>
        </form>
      </details>
      <AccountFilters
        onSearch={(value) => {
          setPage(0);
          setAccountQuery(value);
        }}
      />
      <Alert error={accounts.error} onRetry={accounts.reload} />
      <div className="panel">
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Họ tên</th>
                <th>Email</th>
                <th>Vai trò</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {accounts.data?.content?.map((a) => (
                <AccountRow key={a.id} account={a} reload={accounts.reload} />
              ))}
            </tbody>
          </table>
        </div>
        <div className="pagination">
          <button
            disabled={!accounts.data || accounts.data.first}
            onClick={() => setPage(page - 1)}
          >
            Trang trước
          </button>
          <span>Trang {page + 1}</span>
          <button
            disabled={!accounts.data || accounts.data.last}
            onClick={() => setPage(page + 1)}
          >
            Trang sau
          </button>
        </div>
      </div>
      <details className="panel">
        <summary>Nhật ký gần đây</summary>
        <Alert error={audit.error} onRetry={audit.reload} />
        {audit.data?.content?.map((event) => (
          <p key={event.id}>
            {event.createdAt?.replace("T", " ").slice(0, 16)} · {event.actor} ·{" "}
            {event.action} · {event.resourceType} #{event.resourceId}
          </p>
        ))}
      </details>
    </section>
  );
}
function AccountFilters({ onSearch }) {
  const [f, setF] = useState({
    name: "",
    email: "",
    phone: "",
    role: "",
    enabled: "",
    order: "nameAsc",
    secondary: "none",
    size: "10",
  });
  const change = (e) => setF({ ...f, [e.target.name]: e.target.value });
  function submit(e) {
    e.preventDefault();
    const q = new URLSearchParams();
    Object.entries(f).forEach(([k, v]) => {
      if (v !== "") q.set(k, v);
    });
    onSearch(q.toString());
  }
  return (
    <details className="panel">
      <summary>Lọc tài khoản</summary>
      <form className="filters" onSubmit={submit}>
        <label>
          Họ tên
          <input name="name" value={f.name} onChange={change} />
        </label>
        <label>
          Email
          <input name="email" value={f.email} onChange={change} />
        </label>
        <label>
          Điện thoại
          <input name="phone" value={f.phone} onChange={change} />
        </label>
        <label>
          Vai trò
          <select name="role" value={f.role} onChange={change}>
            <option value="">Tất cả</option>
            <option value="TENANT">Người thuê</option>
            <option value="LANDLORD">Chủ nhà</option>
            <option value="ADMIN">Admin</option>
          </select>
        </label>
        <label>
          Trạng thái
          <select name="enabled" value={f.enabled} onChange={change}>
            <option value="">Tất cả</option>
            <option value="true">Hoạt động</option>
            <option value="false">Đã khóa</option>
          </select>
        </label>
        <label>
          Sắp xếp
          <select name="order" value={f.order} onChange={change}>
            <option value="nameAsc">Tên A–Z</option>
            <option value="nameDesc">Tên Z–A</option>
            <option value="emailAsc">Email</option>
            <option value="newest">Mới nhất</option>
          </select>
        </label>
        <label>
          Sắp xếp phụ
          <select name="secondary" value={f.secondary} onChange={change}>
            <option value="none">Mặc định</option>
            <option value="roleAsc">Vai trò</option>
            <option value="enabledFirst">Hoạt động trước</option>
            <option value="emailAsc">Email</option>
          </select>
        </label>
        <label>
          Mỗi trang
          <select name="size" value={f.size} onChange={change}>
            {[10, 20, 50, 100].map((n) => (
              <option key={n}>{n}</option>
            ))}
          </select>
        </label>
        <button>Tìm tài khoản</button>
      </form>
    </details>
  );
}
function AccountRow({ account, reload }) {
  const [role, setRole] = useState(account.role),
    [enabled, setEnabled] = useState(account.enabled),
    [editing, setEditing] = useState(false),
    [name, setName] = useState(account.name),
    [phone, setPhone] = useState(account.phone || ""),
    [error, setError] = useState("");
  async function saveProfile() {
    try {
      await api(`/api/v1/admin/accounts/${account.id}/profile`, {
        method: "PUT",
        body: { name, phone },
      });
      setEditing(false);
      setError("");
      reload();
    } catch (e) {
      setError(e.message);
    }
  }
  return (
    <tr>
      <td>
        {editing ? (
          <>
            <label>
              Họ tên
              <input value={name} onChange={(e) => setName(e.target.value)} />
            </label>
            <label>
              Điện thoại
              <input value={phone} onChange={(e) => setPhone(e.target.value)} />
            </label>
            <button onClick={saveProfile}>Lưu hồ sơ</button>
            <Alert error={error} />
          </>
        ) : (
          <>
            {account.name}
            <br />
            <small>{account.phone}</small>
            <br />
            <button className="secondary" onClick={() => setEditing(true)}>
              Sửa hồ sơ
            </button>
          </>
        )}
      </td>
      <td>{account.email}</td>
      <td>
        <select value={role} onChange={(e) => setRole(e.target.value)}>
          <option value="TENANT">Người thuê</option>
          <option value="LANDLORD">Chủ nhà</option>
          <option value="ADMIN">Admin</option>
        </select>
      </td>
      <td>
        <label className="check">
          <input
            type="checkbox"
            checked={enabled}
            onChange={(e) => setEnabled(e.target.checked)}
          />{" "}
          Hoạt động
        </label>
      </td>
      <td>
        <Action
          successText="Đã lưu thay đổi."
          reload={reload}
          run={() =>
            api(`/api/v1/admin/accounts/${account.id}`, {
              method: "PUT",
              body: { role, enabled },
            })
          }
        >
          Lưu
        </Action>
      </td>
    </tr>
  );
}
