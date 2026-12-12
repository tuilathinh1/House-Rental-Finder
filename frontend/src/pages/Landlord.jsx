import React, { useEffect, useState } from "react";
import { api, login } from "../api";
import { kinds, statuses, money, go, useLoad, Alert, Action, Card } from "../shared";

export function Mine() {
  const [filters, setFilters] = useState({
      keyword: "",
      district: "",
      status: "",
      minRent: "",
      maxRent: "",
      order: "newest",
      secondary: "none",
      size: "10",
    }),
    [params, setParams] = useState("page=0&size=10");
  const list = useLoad("/api/v1/my-listings?" + params);
  const change = (e) =>
    setFilters({ ...filters, [e.target.name]: e.target.value });
  function search(e) {
    e.preventDefault();
    const q = new URLSearchParams();
    Object.entries(filters).forEach(([k, v]) => {
      if (v !== "") q.set(k, v);
    });
    q.set("page", "0");
    setParams(q.toString());
  }
  function page(n) {
    const q = new URLSearchParams(params);
    q.set("page", n);
    setParams(q.toString());
  }
  return (
    <section>
      <div className="section-head">
        <div>
          <p className="eyebrow">CHỦ NHÀ</p>
          <h1>Tin của tôi</h1>
        </div>
        <div className="actions">
          <a href="/listings/export">Xuất CSV</a>
          <a className="button" href="#/tin/moi">
            + Đăng tin
          </a>
        </div>
      </div>
      <form className="filters panel" onSubmit={search}>
        <label>
          Tên tin
          <input name="keyword" value={filters.keyword} onChange={change} />
        </label>
        <label>
          Khu vực
          <input name="district" value={filters.district} onChange={change} />
        </label>
        <label>
          Trạng thái
          <select name="status" value={filters.status} onChange={change}>
            <option value="">Tất cả</option>
            {["PENDING", "REJECTED", "AVAILABLE", "ARCHIVED"].map((s) => (
              <option value={s} key={s}>
                {statuses[s]}
              </option>
            ))}
          </select>
        </label>
        <label>
          Giá từ
          <input
            type="number"
            min="0"
            name="minRent"
            value={filters.minRent}
            onChange={change}
          />
        </label>
        <label>
          Giá đến
          <input
            type="number"
            min="0"
            name="maxRent"
            value={filters.maxRent}
            onChange={change}
          />
        </label>
        <label>
          Sắp xếp
          <select name="order" value={filters.order} onChange={change}>
            <option value="newest">Mới nhất</option>
            <option value="priceAsc">Giá tăng</option>
            <option value="priceDesc">Giá giảm</option>
          </select>
        </label>
        <label>
          Sắp xếp phụ
          <select name="secondary" value={filters.secondary} onChange={change}>
            <option value="none">Mặc định</option>
            <option value="areaAsc">Diện tích tăng</option>
            <option value="areaDesc">Diện tích giảm</option>
            <option value="bedroomsAsc">Phòng ngủ tăng</option>
            <option value="bedroomsDesc">Phòng ngủ giảm</option>
          </select>
        </label>
        <label>
          Số tin mỗi trang
          <select name="size" value={filters.size} onChange={change}>
            {[10, 20, 50, 100].map((n) => (
              <option key={n}>{n}</option>
            ))}
          </select>
        </label>
        <button>Tìm tin</button>
      </form>
      <Alert error={list.error} onRetry={list.reload} />
      {list.loading ? (
        <p>Đang tải…</p>
      ) : !list.data?.content?.length ? (
        <p className="empty">Không có tin phù hợp.</p>
      ) : (
        <>
          <p>Có {list.data.totalElements} tin phù hợp.</p>
          <div className="grid">
            {list.data.content.map((item) => (
              <Card key={item.id} item={item} privatePhoto>
                {item.status !== "ARCHIVED" && (
                  <div className="actions">
                    <a href={`#/tin/sua/${item.id}`}>Sửa</a>
                    <a href={`#/tin/anh/${item.id}`}>Quản lý ảnh</a>
                    <Action
                      danger
                      confirmText="Ẩn tin này khỏi trang tìm kiếm?"
                      reload={list.reload}
                      run={() =>
                        api(`/api/v1/listings/${item.id}`, { method: "DELETE" })
                      }
                    >
                      Ẩn tin
                    </Action>
                  </div>
                )}
              </Card>
            ))}
          </div>
          <div className="pagination">
            <button
              disabled={list.data.first}
              onClick={() => page(list.data.pageNumber - 1)}
            >
              Trang trước
            </button>
            <span>
              Trang {list.data.pageNumber + 1}/{list.data.totalPages}
            </span>
            <button
              disabled={list.data.last}
              onClick={() => page(list.data.pageNumber + 1)}
            >
              Trang sau
            </button>
          </div>
        </>
      )}
    </section>
  );
}
const blankListing = {
  title: "",
  district: "",
  province: "",
  ward: "",
  address: "",
  category: "ROOM",
  monthlyRent: "",
  bedrooms: 1,
  area: "",
  description: "",
  amenityIds: [],
};
export function ListingEditor({ id }) {
  const [f, setF] = useState(blankListing),
    [amenities, setAmenities] = useState([]),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  const [provinces, setProvinces] = useState([]);
  const [wards, setWards] = useState([]);
  const [locationError, setLocationError] = useState("");
  useEffect(() => {
    const controller = new AbortController();
    fetch("https://provinces.open-api.vn/api/v2/p/", { signal: controller.signal })
      .then((r) => { if (!r.ok) throw new Error(); return r.json(); })
      .then(setProvinces)
      .catch((e) => { if (e.name !== "AbortError") setLocationError("Không tải được tỉnh/thành phố. Kiểm tra mạng và tải lại trang."); });
    return () => controller.abort();
  }, []);
  useEffect(() => {
    const controller = new AbortController();
    setWards([]);
    const province = provinces.find((p) => p.name === f.province);
    if (province) {
      setLocationError("");
      fetch(`https://provinces.open-api.vn/api/v2/p/${province.code}?depth=2`, { signal: controller.signal })
        .then((r) => { if (!r.ok) throw new Error(); return r.json(); })
        .then((data) => setWards(data.wards || []))
        .catch((e) => { if (e.name !== "AbortError") setLocationError("Không tải được phường/xã. Kiểm tra mạng và tải lại trang."); });
    }
    return () => controller.abort();
  }, [f.province, provinces]);
  useEffect(() => {
    api("/api/v1/amenities")
      .then(setAmenities)
      .catch((x) => setError(x.message));
    if (id)
      api(`/api/v1/my-listings/${id}`)
        .then(setF)
        .catch((x) => setError(x.message));
  }, [id]);
  const change = (e) => {
    const { name, value } = e.target;
    setF((old) => ({
      ...old, [name]: value,
      ...(name === "province" ? { ward: "", district: "" } : {}),
      ...(name === "ward" ? { district: value } : {}),
    }));
  };
  const check = (e) =>
    setF({
      ...f,
      amenityIds: e.target.checked
        ? [...f.amenityIds, Number(e.target.value)]
        : f.amenityIds.filter((x) => x !== Number(e.target.value)),
    });
  async function save(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await api(id ? `/api/v1/listings/${id}` : "/api/v1/listings", {
        method: id ? "PUT" : "POST",
        body: {
          ...f,
          monthlyRent: Number(f.monthlyRent),
          bedrooms: Number(f.bedrooms),
          area: Number(f.area),
        },
      });
      go("/tin");
    } catch (x) {
      setError(x.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <section className="narrow panel">
      <p>
        <a href="#/tin">← Tin của tôi</a>
      </p>
      <h1>{id ? "Sửa tin" : "Đăng tin nhà"}</h1>
      <p>Tin mới sẽ được quản trị viên duyệt trước khi hiển thị.</p>
      <Alert error={error} />
      <Alert error={locationError} />
      <form onSubmit={save} className="stack">
        <label>
          Tiêu đề
          <input
            name="title"
            required
            maxLength="160"
            value={f.title}
            onChange={change}
          />
        </label>
        <label>
          Loại nhà
          <select
            name="category"
            value={f.category || "OTHER"}
            onChange={change}
          >
            {Object.entries(kinds).map(([k, v]) => (
              <option key={k} value={k}>
                {v}
              </option>
            ))}
          </select>
        </label>
        <label>
          Tỉnh / thành phố
          <select name="province" required value={f.province || ""} onChange={change}>
            <option value="">Chọn tỉnh / thành phố</option>
            {provinces.map((p) => <option key={p.code} value={p.name}>{p.name}</option>)}
          </select>
        </label>
        <label>
          Phường / xã
          <select name="ward" required value={f.ward || ""} onChange={change} disabled={!f.province || !wards.length}>
            <option value="">Chọn phường / xã</option>
            {wards.map((w) => <option key={w.code} value={w.name}>{w.name}</option>)}
          </select>
        </label>
        <label>
          Số nhà và tên đường
          <input
            name="address"
            required
            maxLength="250"
            value={f.address}
            onChange={change}
            placeholder="Ví dụ: 12 đường Võ Văn Ngân"
          />
        </label>
        <label>
          Giá mỗi tháng (đ)
          <input
            name="monthlyRent"
            type="number"
            min="1"
            required
            value={f.monthlyRent}
            onChange={change}
          />
        </label>
        <label>
          Số phòng ngủ
          <input
            name="bedrooms"
            type="number"
            min="0"
            max="100"
            required
            value={f.bedrooms}
            onChange={change}
          />
        </label>
        <label>
          Diện tích (m²)
          <input
            name="area"
            type="number"
            min="1"
            max="100000"
            required
            value={f.area}
            onChange={change}
          />
        </label>
        <label>
          Mô tả
          <textarea
            name="description"
            required
            maxLength="3000"
            value={f.description}
            onChange={change}
          />
        </label>
        <fieldset>
          <legend>Tiện ích</legend>
          {amenities.map((a) => (
            <label className="check" key={a.id}>
              <input
                type="checkbox"
                value={a.id}
                checked={f.amenityIds?.includes(a.id) || false}
                onChange={check}
              />
              {a.name}
            </label>
          ))}
        </fieldset>
        <button disabled={busy || !f.province || !f.ward || !wards.some((w) => w.name === f.ward)}>{busy ? "Đang lưu…" : "Lưu tin"}</button>
      </form>
    </section>
  );
}
export function Photos({ id }) {
  const list = useLoad(`/api/v1/my-listings/${id}/photos`, []),
    [file, setFile] = useState(null),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  async function upload(e) {
    e.preventDefault();
    if (!file) return;
    const body = new FormData();
    body.append("file", file);
    setBusy(true);
    try {
      await api(`/api/v1/my-listings/${id}/photos`, { method: "POST", body });
      setFile(null);
      e.target.reset();
      list.reload();
      setError("");
    } catch (x) {
      setError(x.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <section>
      <p>
        <a href="#/tin">← Tin của tôi</a>
      </p>
      <h1>Ảnh tin nhà</h1>
      <p>Tối đa 5 ảnh JPEG hoặc PNG, mỗi ảnh dưới 2 MB.</p>
      <Alert error={error || list.error} />
      <form className="panel stack" onSubmit={upload}>
        <label>
          Chọn ảnh
          <input
            type="file"
            required
            accept="image/jpeg,image/png"
            onChange={(e) => setFile(e.target.files[0])}
          />
        </label>
        <button disabled={busy}>{busy ? "Đang tải…" : "Tải ảnh"}</button>
      </form>
      <div className="grid">
        {list.data?.map((photo) => (
          <article className="card" key={photo}>
            <img src={`/private-photos/${photo}`} alt="Ảnh tin nhà" />
            <div className="card-body">
              <Action
                danger
                confirmText="Xóa ảnh này khỏi tin đăng?"
                reload={list.reload}
                run={() =>
                  api(`/api/v1/my-listings/${id}/photos/${photo}`, {
                    method: "DELETE",
                  })
                }
              >
                Xóa ảnh
              </Action>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
