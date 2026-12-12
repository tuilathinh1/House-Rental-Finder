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

export function Favorites() {
  const list = useLoad("/api/v1/favorites", []);
  return (
    <section>
      <h1>Tin yêu thích</h1>
      <Alert error={list.error} onRetry={list.reload} />
      {list.loading ? (
        <p>Đang tải…</p>
      ) : !list.data?.length ? (
        <p className="empty">Bạn chưa lưu tin nào.</p>
      ) : (
        <div className="grid">
          {list.data.map((x) => (
            <Card key={x.id} item={x}>
              <Action
                danger
                confirmText="Bỏ tin này khỏi danh sách yêu thích?"
                reload={list.reload}
                run={() =>
                  api(`/api/v1/favorites/${x.id}`, { method: "DELETE" })
                }
              >
                Bỏ yêu thích
              </Action>
            </Card>
          ))}
        </div>
      )}
    </section>
  );
}
export function Viewings({ user }) {
  const [page, setPage] = useState(0),
    [params, setParams] = useState("size=10");
  const owner = user?.role === "LANDLORD";
  const list = useLoad(
    `/api/v1/viewings/${owner ? "received" : "mine"}?${params}&page=${page}`,
  );
  const [editing, setEditing] = useState(null),
    [time, setTime] = useState(""),
    [message, setMessage] = useState(""),
    [error, setError] = useState("");
  const saveSubmit = useSingleSubmission();
  async function save(e) {
    e.preventDefault();
    await saveSubmit.run(async () => {
      try {
        await api(`/api/v1/viewings/${editing}/edit`, {
          method: "PUT",
          body: { requestedAt: time, message },
        });
        setEditing(null);
        list.reload();
        setError("");
      } catch (x) {
        setError(x.message);
      }
    });
  }
  return (
    <section>
      <h1>{owner ? "Yêu cầu xem nhà" : "Lịch xem của tôi"}</h1>
      <ViewingFilters
        onSearch={(value) => {
          setPage(0);
          setParams(value);
        }}
      />
      <Alert error={list.error || error} />
      {list.loading ? (
        <p>Đang tải…</p>
      ) : !list.data?.content?.length ? (
        <p className="empty">Chưa có lịch xem nhà.</p>
      ) : (
        list.data.content.map((v) => (
          <article className="panel" key={v.id}>
            <h2>{v.title}</h2>
            <p>Người thuê: {v.tenant}</p>
            <p>
              Thời gian: {v.requestedAt?.replace("T", " ")} ·{" "}
              {statuses[v.status] || v.status}
            </p>
            <p>{v.message}</p>
            {editing === v.id ? (
              <form className="stack" onSubmit={save}>
                <label>
                  Thời gian
                  <input
                    type="datetime-local"
                    required
                    value={time}
                    onChange={(e) => setTime(e.target.value)}
                  />
                </label>
                <label>
                  Lời nhắn
                  <textarea
                    maxLength="500"
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                  />
                </label>
                <button disabled={saveSubmit.busy}>
                  {saveSubmit.busy ? "Đang lưu…" : "Lưu"}
                </button>
                <button
                  type="button"
                  className="secondary"
                  onClick={() => setEditing(null)}
                >
                  Đóng
                </button>
              </form>
            ) : (
              <div className="actions">
                {owner && v.status === "PENDING" && (
                  <>
                    <Action
                      reload={list.reload}
                      run={() =>
                        api(`/api/v1/viewings/${v.id}/respond`, {
                          method: "POST",
                          body: { status: "CONFIRMED" },
                        })
                      }
                    >
                      Xác nhận
                    </Action>
                    <Action
                      danger
                      confirmText="Từ chối lịch hẹn xem nhà này?"
                      reload={list.reload}
                      run={() =>
                        api(`/api/v1/viewings/${v.id}/respond`, {
                          method: "POST",
                          body: { status: "DECLINED" },
                        })
                      }
                    >
                      Từ chối
                    </Action>
                  </>
                )}
                {!owner && v.status === "PENDING" && (
                  <button
                    className="secondary"
                    onClick={() => {
                      setEditing(v.id);
                      setTime(v.requestedAt?.slice(0, 16) || "");
                      setMessage(v.message || "");
                    }}
                  >
                    Sửa lịch
                  </button>
                )}
                {!owner && ["PENDING", "CONFIRMED"].includes(v.status) && (
                  <Action
                    danger
                    confirmText="Hủy lịch hẹn xem nhà này?"
                    reload={list.reload}
                    run={() =>
                      api(`/api/v1/viewings/${v.id}/cancel`, { method: "POST" })
                    }
                  >
                    Hủy lịch
                  </Action>
                )}
              </div>
            )}
          </article>
        ))
      )}
      <div className="pagination">
        <button
          disabled={!list.data || list.data.first}
          onClick={() => setPage(page - 1)}
        >
          Trang trước
        </button>
        <span>Trang {page + 1}</span>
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
function ViewingFilters({ onSearch }) {
  const [f, setF] = useState({
    title: "",
    district: "",
    tenantName: "",
    status: "",
    from: "",
    to: "",
    size: "10",
    order: "newest",
    secondary: "none",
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
    <form className="filters panel" onSubmit={submit}>
      <label>
        Tên tin
        <input name="title" value={f.title} onChange={change} />
      </label>
      <label>
        Khu vực
        <input name="district" value={f.district} onChange={change} />
      </label>
      <label>
        Người thuê
        <input name="tenantName" value={f.tenantName} onChange={change} />
      </label>
      <label>
        Trạng thái
        <select name="status" value={f.status} onChange={change}>
          <option value="">Tất cả</option>
          {["PENDING", "CONFIRMED", "DECLINED", "CANCELLED", "EXPIRED"].map(
            (s) => (
              <option key={s} value={s}>
                {statuses[s]}
              </option>
            ),
          )}
        </select>
      </label>
      <label>
        Từ ngày
        <input type="date" name="from" value={f.from} onChange={change} />
      </label>
      <label>
        Đến ngày
        <input type="date" name="to" value={f.to} onChange={change} />
      </label>
      <label>
        Sắp xếp
        <select name="order" value={f.order} onChange={change}>
          <option value="newest">Mới nhất</option>
          <option value="oldest">Cũ nhất</option>
          <option value="status">Trạng thái</option>
        </select>
      </label>
      <label>
        Sắp xếp phụ
        <select name="secondary" value={f.secondary} onChange={change}>
          <option value="none">Mặc định</option>
          <option value="newest">Mới nhất</option>
          <option value="oldest">Cũ nhất</option>
          <option value="status">Trạng thái</option>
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
      <button>Tìm lịch</button>
    </form>
  );
}
