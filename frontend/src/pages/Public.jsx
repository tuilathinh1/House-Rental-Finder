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
import { listingSize } from "../format";

export function Listings() {
  const [filters, setFilters] = useState({
    keyword: "",
    province: "",
    ward: "",
    district: "",
    category: "",
    amenityId: "",
    minRent: "",
    maxRent: "",
    minBedrooms: "",
    minArea: "",
    order: "newest",
    secondary: "none",
    size: "10",
  });
  const [amenities, setAmenities] = useState([]),
    [suggestions, setSuggestions] = useState([]);
  useEffect(() => {
    api("/api/v1/amenities")
      .then(setAmenities)
      .catch(() => setAmenities([]));
  }, []);
  useEffect(() => {
    const q = filters.district.trim();
    if (q.length < 3) {
      setSuggestions([]);
      return;
    }
    const controller = new AbortController();
    const timer = setTimeout(() => {
      const params = new URLSearchParams({
        q,
        limit: "10",
        bbox: "102.1,8.1,109.6,23.4",
      });
      fetch(`https://photon.komoot.io/api/?${params}`, {
        signal: controller.signal,
      })
        .then((r) => {
          if (!r.ok) throw new Error();
          return r.json();
        })
        .then((data) =>
          setSuggestions(
            (data.features || [])
              .map((x) => x.properties)
              .filter((x) => x.countrycode === "VN" && x.name),
          ),
        )
        .catch(() => setSuggestions([]));
    }, 1000);
    return () => {
      clearTimeout(timer);
      controller.abort();
    };
  }, [filters.district]);
  const [provinces, setProvinces] = useState([]),
    [wards, setWards] = useState([]),
    [locationError, setLocationError] = useState("");
  useEffect(() => {
    fetch("https://provinces.open-api.vn/api/v2/p/")
      .then((r) => {
        if (!r.ok) throw new Error();
        return r.json();
      })
      .then(setProvinces)
      .catch(() =>
        setLocationError(
          "Không tải được danh sách địa phương; bạn vẫn có thể nhập khu vực.",
        ),
      );
  }, []);
  useEffect(() => {
    let active = true;
    setWards([]);
    const selected = provinces.find((p) => p.name === filters.province);
    if (selected)
      fetch(`https://provinces.open-api.vn/api/v2/p/${selected.code}?depth=2`)
        .then((r) => {
          if (!r.ok) throw new Error();
          return r.json();
        })
        .then((x) => {
          if (active) setWards(x.wards || []);
        })
        .catch(() => {
          if (active) setLocationError("Không tải được danh sách phường/xã.");
        });
    return () => {
      active = false;
    };
  }, [filters.province, provinces]);
  const [params, setParams] = useState("page=0&size=10");
  const { data, error, loading } = useLoad("/api/v1/listing-cards?" + params);
  const input = (e) =>
    setFilters({
      ...filters,
      [e.target.name]: e.target.value,
      ...(e.target.name === "province" ? { ward: "" } : {}),
    });
  const search = (e) => {
    e.preventDefault();
    const q = new URLSearchParams();
    Object.entries(filters).forEach(([k, v]) => {
      if (v !== "") q.set(k, v);
    });
    q.set("page", "0");
    setParams(q.toString());
  };
  const page = (n) => {
    const q = new URLSearchParams(params);
    q.set("page", n);
    setParams(q.toString());
    window.scrollTo(0, 0);
  };
  return (
    <>
      <section className="hero">
        <p className="eyebrow">KHÔNG GIAN SỐNG CỦA BẠN</p>
        <h1>Tìm nơi bạn muốn gọi là nhà</h1>
        <p>Khám phá phòng trọ, căn hộ và nhà cho thuê phù hợp với nhu cầu.</p>
      </section>
      <section className="panel">
        <div className="section-head">
          <div>
            <p className="eyebrow">TÌM KIẾM</p>
            <h2>Lọc theo nhu cầu</h2>
          </div>
          <details>
            <summary>Hướng dẫn tìm</summary>
            <p>
              Nhập khu vực hoặc tên đường, chọn loại nhà và khoảng giá. Các điều
              kiện có thể kết hợp.
            </p>
          </details>
        </div>
        <Alert error={locationError} />
        <form className="filters" onSubmit={search}>
          <label>
            Tên tin
            <input
              name="keyword"
              value={filters.keyword}
              onChange={input}
              placeholder="Nhập tên tin"
            />
          </label>
          <label>
            Tỉnh / thành phố
            <select name="province" value={filters.province} onChange={input}>
              <option value="">Tất cả</option>
              {provinces.map((p) => (
                <option key={p.code} value={p.name}>
                  {p.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Phường / xã
            <select
              name="ward"
              value={filters.ward}
              onChange={input}
              disabled={!filters.province}
            >
              <option value="">Tất cả</option>
              {wards.map((w) => (
                <option key={w.code} value={w.name}>
                  {w.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Khu vực hoặc đường
            <input
              name="district"
              list="street-options"
              value={filters.district}
              onChange={input}
              placeholder="Ví dụ: Thủ Đức"
            />
          </label>
          <datalist id="street-options">
            {suggestions.map((s, i) => (
              <option
                key={`${s.osm_id}-${i}`}
                value={s.name}
                label={[s.district, s.city, s.state].filter(Boolean).join(", ")}
              />
            ))}
          </datalist>
          <label>
            Loại nhà
            <select name="category" value={filters.category} onChange={input}>
              <option value="">Tất cả</option>
              {Object.entries(kinds).map(([k, v]) => (
                <option key={k} value={k}>
                  {v}
                </option>
              ))}
            </select>
          </label>
          <label>
            Tiện ích
            <select name="amenityId" value={filters.amenityId} onChange={input}>
              <option value="">Tất cả</option>
              {amenities.map((a) => (
                <option value={a.id} key={a.id}>
                  {a.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Giá từ (đ/tháng)
            <input
              type="number"
              min="0"
              name="minRent"
              value={filters.minRent}
              onChange={input}
            />
          </label>
          <label>
            Giá đến (đ/tháng)
            <input
              type="number"
              min="0"
              name="maxRent"
              value={filters.maxRent}
              onChange={input}
            />
          </label>
          <label>
            Diện tích từ (m²)
            <input
              type="number"
              min="0"
              name="minArea"
              value={filters.minArea}
              onChange={input}
            />
          </label>
          <label>
            Phòng ngủ từ
            <input
              type="number"
              min="0"
              name="minBedrooms"
              value={filters.minBedrooms}
              onChange={input}
            />
          </label>
          <label>
            Sắp xếp
            <select name="order" value={filters.order} onChange={input}>
              <option value="newest">Mới nhất</option>
              <option value="priceAsc">Giá tăng dần</option>
              <option value="priceDesc">Giá giảm dần</option>
            </select>
          </label>
          <label>
            Sắp xếp phụ
            <select name="secondary" value={filters.secondary} onChange={input}>
              <option value="none">Mặc định</option>
              <option value="areaAsc">Diện tích tăng</option>
              <option value="areaDesc">Diện tích giảm</option>
              <option value="bedroomsAsc">Phòng ngủ tăng</option>
              <option value="bedroomsDesc">Phòng ngủ giảm</option>
            </select>
          </label>
          <label>
            Số tin mỗi trang
            <select name="size" value={filters.size} onChange={input}>
              {[10, 20, 50, 100].map((n) => (
                <option key={n}>{n}</option>
              ))}
            </select>
          </label>
          <button>Tìm nhà</button>
        </form>
        <small>
          Dữ liệu địa điểm từ{" "}
          <a href="https://provinces.open-api.vn/">Vietnam Provinces API</a>;
          gợi ý đường từ Photon /{" "}
          <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>.
        </small>
      </section>
      <section>
        <div className="section-head">
          <div>
            <p className="eyebrow">KHÁM PHÁ</p>
            <h2>Nhà cho thuê</h2>
          </div>
          <p>{data && `${data.totalElements} tin phù hợp`}</p>
        </div>
        <Alert error={error} />
        {loading ? (
          <p>Đang tải tin…</p>
        ) : !data?.content?.length ? (
          <p className="empty">Chưa có tin phù hợp. Hãy thử thay đổi bộ lọc.</p>
        ) : (
          <>
            <div className="grid">
              {data.content.map((x) => (
                <Card key={x.id} item={x} />
              ))}
            </div>
            <div className="pagination">
              <button
                disabled={data.first}
                onClick={() => page(data.pageNumber - 1)}
              >
                Trang trước
              </button>
              <span>
                Trang {data.pageNumber + 1} / {data.totalPages}
              </span>
              <button
                disabled={data.last}
                onClick={() => page(data.pageNumber + 1)}
              >
                Trang sau
              </button>
            </div>
          </>
        )}
      </section>
    </>
  );
}
export function Auth({ register = false, onLogin }) {
  const [form, setForm] = useState({
      name: "",
      email: "",
      password: "",
      confirmPassword: "",
      role: "TENANT",
    }),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  const [step, setStep] = useState(1);
  const field = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  async function submit(e) {
    e.preventDefault();
    if (register && step === 1) {
      setError("");
      setStep(2);
      return;
    }
    if (register && form.password !== form.confirmPassword) {
      setError("Mật khẩu xác nhận không khớp.");
      return;
    }
    setBusy(true);
    try {
      if (register) {
        await api("/api/v1/register", { method: "POST", body: form });
      }
      const u = await login(form.email, form.password);
      onLogin(u);
      go("/");
    } catch (x) {
      setError(x.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <section className="narrow panel">
      <p className="eyebrow">TÀI KHOẢN</p>
      <h1>{register ? "Tạo tài khoản" : "Chào mừng trở lại"}</h1>
      {register && <p>Bước {step} / 2</p>}
      <Alert error={error} />
      <form onSubmit={submit} className="stack">
        {register && step === 1 && (
          <label>
            Họ và tên
            <input
              name="name"
              value={form.name}
              onChange={field}
              required
              maxLength="120"
            />
          </label>
        )}
        {(!register || step === 1) && (
          <label>
            Email
            <input
              name="email"
              type="email"
              value={form.email}
              onChange={field}
              required
            />
          </label>
        )}
        {register && step === 1 && (
          <label>
            Vai trò
            <select name="role" value={form.role} onChange={field}>
              <option value="TENANT">Người thuê</option>
              <option value="LANDLORD">Chủ nhà</option>
            </select>
          </label>
        )}
        {(!register || step === 2) && (
          <label>
            Mật khẩu
            <input
              name="password"
              type="password"
              value={form.password}
              onChange={field}
              required
              minLength="8"
            />
          </label>
        )}
        {register && step === 2 && (
          <label>
            Xác nhận mật khẩu
            <input
              name="confirmPassword"
              type="password"
              value={form.confirmPassword}
              onChange={field}
              required
              minLength="8"
            />
          </label>
        )}
        <button disabled={busy}>
          {busy
            ? "Đang xử lý…"
            : register
              ? step === 1
                ? "Tiếp tục"
                : "Đăng ký"
              : "Đăng nhập"}
        </button>
        {register && step === 2 && (
          <button
            type="button"
            className="secondary"
            onClick={() => setStep(1)}
          >
            Quay lại
          </button>
        )}
      </form>
      <p>
        {register ? (
          <a href="#/dang-nhap">Đã có tài khoản? Đăng nhập</a>
        ) : (
          <a href="#/dang-ky">Chưa có tài khoản? Đăng ký</a>
        )}
      </p>
    </section>
  );
}

export function Detail({ id, user }) {
  const { data: listing, error, loading } = useLoad(`/api/v1/listings/${id}`);
  const { data: photos } = useLoad(`/api/v1/listings/${id}/photos`, []);
  const [selected, setSelected] = useState(null),
    [time, setTime] = useState(""),
    [message, setMessage] = useState(""),
    [notice, setNotice] = useState(""),
    [problem, setProblem] = useState("");
  const [reviewQuery, setReviewQuery] = useState("page=0&size=10");
  const reviews = useLoad(`/api/v1/listings/${id}/reviews?${reviewQuery}`);
  function reviewPage(page) {
    const q = new URLSearchParams(reviewQuery);
    q.set("page", page);
    setReviewQuery(q.toString());
  }
  const [review, setReview] = useState({ rating: 5, comment: "" });
  const [reviewProblem, setReviewProblem] = useState("");
  const viewingSubmit = useSingleSubmission();
  const reviewSubmit = useSingleSubmission();
  async function request(e) {
    e.preventDefault();
    await viewingSubmit.run(async () => {
      setNotice("");
      setProblem("");
      try {
        await api("/api/v1/viewings", {
          method: "POST",
          body: { listingId: Number(id), requestedAt: time, message },
        });
        setNotice("Đã gửi yêu cầu xem nhà.");
        setTime("");
        setMessage("");
      } catch (x) {
        setProblem(x.message);
      }
    });
  }
  async function sendReview(e) {
    e.preventDefault();
    await reviewSubmit.run(async () => {
      try {
        await api(`/api/v1/listings/${id}/reviews`, {
          method: "POST",
          body: { ...review, rating: Number(review.rating) },
        });
        setReview({ rating: 5, comment: "" });
        reviews.reload();
        setReviewProblem("");
      } catch (x) {
        setReviewProblem(x.message);
      }
    });
  }
  if (loading) return <p>Đang tải tin…</p>;
  if (error) return <Alert error={error} />;
  if (!listing) return null;
  return (
    <>
      <p>
        <a href="#/">← Danh sách nhà</a>
      </p>
      <section className="detail-layout">
        <div>
          <h1>{listing.title}</h1>
          <p>
            {listing.district} · {listing.address}
          </p>
          {photos?.length > 0 ? (
            <>
              <img
                className="detail-image"
                src={`/photos/${selected || photos[0]}`}
                alt="Ảnh nhà"
              />
              <div className="thumbnails">
                {photos.map((x) => (
                  <button
                    className="thumb"
                    key={x}
                    onClick={() => setSelected(x)}
                  >
                    <img src={`/photos/${x}`} alt="Chọn ảnh nhà" />
                  </button>
                ))}
              </div>
            </>
          ) : (
            <div className="no-image detail-image">Chưa có ảnh</div>
          )}
          <article className="panel">
            <h2>Mô tả</h2>
            <p>{listing.description}</p>
            <h3>Tiện ích</h3>
            <p>
              {listing.amenities?.join(", ") || "Chưa có thông tin tiện ích"}
            </p>
          </article>
          <section className="panel">
            <h2>Đánh giá</h2>
            <ReviewFilters onSearch={setReviewQuery} />
            <Alert error={reviews.error} onRetry={reviews.reload} />
            {reviews.loading ? (
              <p>Đang tải…</p>
            ) : reviews.data?.content?.length ? (
              reviews.data.content.map((r) => (
                <ReviewEntry
                  key={r.id}
                  review={r}
                  listingId={id}
                  reload={reviews.reload}
                />
              ))
            ) : (
              <p>Chưa có đánh giá.</p>
            )}
            {reviews.data?.totalPages > 0 && (
              <div className="pagination">
                <button
                  disabled={reviews.data.first}
                  onClick={() => reviewPage(reviews.data.pageNumber - 1)}
                >
                  Trang trước
                </button>
                <span>
                  {reviews.data.pageNumber + 1}/{reviews.data.totalPages}
                </span>
                <button
                  disabled={reviews.data.last}
                  onClick={() => reviewPage(reviews.data.pageNumber + 1)}
                >
                  Trang sau
                </button>
              </div>
            )}
            {user?.role === "TENANT" && (
              <form className="stack" onSubmit={sendReview}>
                <Alert error={reviewProblem} />
                <label>
                  Số sao
                  <select
                    value={review.rating}
                    onChange={(e) =>
                      setReview({ ...review, rating: e.target.value })
                    }
                  >
                    {[5, 4, 3, 2, 1].map((n) => (
                      <option key={n}>{n}</option>
                    ))}
                  </select>
                </label>
                <label>
                  Nhận xét
                  <textarea
                    required
                    maxLength="1500"
                    value={review.comment}
                    onChange={(e) =>
                      setReview({ ...review, comment: e.target.value })
                    }
                  />
                </label>
                <button disabled={reviewSubmit.busy}>
                  {reviewSubmit.busy ? "Đang gửi…" : "Gửi đánh giá"}
                </button>
                <small>
                  Chỉ có thể đánh giá sau lịch xem đã xác nhận và đến giờ.
                </small>
              </form>
            )}
          </section>
        </div>
        <aside>
          <div className="panel sticky">
            <p className="eyebrow">THÔNG TIN CHO THUÊ</p>
            <p className="price big">{money(listing.monthlyRent)} đ / tháng</p>
            <p>
              {listingSize(listing.area, listing.bedrooms)}
            </p>
            <hr />
            <h3>Liên hệ chủ nhà</h3>
            <p>{listing.ownerName || "Chủ nhà"}</p>
            {listing.ownerPhone ? (
              <a href={`tel:${listing.ownerPhone}`}>{listing.ownerPhone}</a>
            ) : (
              <p>Chưa cung cấp số điện thoại.</p>
            )}
            <Alert error={problem} />
            {notice && <p className="success">{notice}</p>}
            {user?.role === "TENANT" ? (
              <>
                <Action
                  successText="Đã lưu tin vào danh sách yêu thích."
                  run={() => api(`/api/v1/favorites/${id}`, { method: "POST" })}
                >
                  ♡ Lưu tin
                </Action>
                <h3>Hẹn xem nhà</h3>
                <form className="stack" onSubmit={request}>
                  <label>
                    Ngày và giờ
                    <input
                      type="datetime-local"
                      value={time}
                      onChange={(e) => setTime(e.target.value)}
                      required
                    />
                  </label>
                  <label>
                    Lời nhắn
                    <textarea
                      value={message}
                      maxLength="500"
                      onChange={(e) => setMessage(e.target.value)}
                    />
                  </label>
                  <button disabled={viewingSubmit.busy}>
                    {viewingSubmit.busy ? "Đang gửi…" : "Gửi yêu cầu"}
                  </button>
                </form>
              </>
            ) : (
              !user && (
                <p>
                  <a href="#/dang-nhap">Đăng nhập</a> để lưu tin hoặc hẹn xem.
                </p>
              )
            )}
          </div>
        </aside>
      </section>
    </>
  );
}
function ReviewFilters({ onSearch }) {
  const [f, setF] = useState({
    author: "",
    keyword: "",
    rating: "",
    from: "",
    to: "",
    order: "newest",
    secondary: "none",
    size: "10",
  });
  const change = (e) => setF({ ...f, [e.target.name]: e.target.value });
  function submit(e) {
    e.preventDefault();
    const q = new URLSearchParams({ page: "0" });
    Object.entries(f).forEach(([k, v]) => {
      if (v !== "") q.set(k, v);
    });
    onSearch(q.toString());
  }
  return (
    <details>
      <summary>Lọc đánh giá</summary>
      <form className="filters" onSubmit={submit}>
        <label>
          Người viết
          <input name="author" value={f.author} onChange={change} />
        </label>
        <label>
          Nội dung
          <input name="keyword" value={f.keyword} onChange={change} />
        </label>
        <label>
          Số sao
          <select name="rating" value={f.rating} onChange={change}>
            <option value="">Tất cả</option>
            {[5, 4, 3, 2, 1].map((n) => (
              <option key={n}>{n}</option>
            ))}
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
            <option value="ratingHigh">Điểm cao</option>
            <option value="ratingLow">Điểm thấp</option>
          </select>
        </label>
        <label>
          Sắp xếp phụ
          <select name="secondary" value={f.secondary} onChange={change}>
            <option value="none">Mặc định</option>
            <option value="newest">Mới nhất</option>
            <option value="oldest">Cũ nhất</option>
            <option value="ratingHigh">Điểm cao</option>
            <option value="ratingLow">Điểm thấp</option>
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
        <button>Tìm đánh giá</button>
      </form>
    </details>
  );
}
function ReviewEntry({ review, listingId, reload }) {
  const [editing, setEditing] = useState(false),
    [data, setData] = useState({
      rating: review.rating,
      comment: review.comment,
      cleanliness: review.cleanliness,
      accuracy: review.accuracy,
    }),
    [error, setError] = useState("");
  const editSubmit = useSingleSubmission();
  async function save(e) {
    e.preventDefault();
    await editSubmit.run(async () => {
      try {
        await api(`/api/v1/listings/${listingId}/reviews/${review.id}`, {
          method: "PUT",
          body: { ...data, rating: Number(data.rating) },
        });
        setEditing(false);
        reload();
      } catch (x) {
        setError(x.message);
      }
    });
  }
  return (
    <article className="review">
      <strong>{review.author}</strong>
      <span> · {review.rating}/5 sao</span>
      {editing ? (
        <form className="stack" onSubmit={save}>
          <Alert error={error} />
          <label>
            Điểm
            <select
              value={data.rating}
              onChange={(e) => setData({ ...data, rating: e.target.value })}
            >
              {[5, 4, 3, 2, 1].map((n) => (
                <option key={n}>{n}</option>
              ))}
            </select>
          </label>
          <label>
            Nhận xét
            <textarea
              required
              maxLength="1500"
              value={data.comment}
              onChange={(e) => setData({ ...data, comment: e.target.value })}
            />
          </label>
          <button disabled={editSubmit.busy}>
            {editSubmit.busy ? "Đang lưu…" : "Lưu"}
          </button>
          <button
            type="button"
            className="secondary"
            onClick={() => setEditing(false)}
          >
            Đóng
          </button>
        </form>
      ) : (
        <>
          <p>{review.comment}</p>
          {review.mine && (
            <div className="actions">
              <button className="secondary" onClick={() => setEditing(true)}>
                Sửa đánh giá
              </button>
              <Action
                danger
                confirmText="Xóa đánh giá của bạn cho tin này?"
                reload={reload}
                run={() =>
                  api(`/api/v1/listings/${listingId}/reviews/${review.id}`, {
                    method: "DELETE",
                  })
                }
              >
                Xóa đánh giá
              </Action>
            </div>
          )}
        </>
      )}
    </article>
  );
}
