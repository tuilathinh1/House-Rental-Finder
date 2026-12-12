import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import { api } from "./api";
import { go } from "./shared";
import { Listings, Auth, Detail } from "./pages/Public";
import { Mine, ListingEditor, Photos } from "./pages/Landlord";
import { Favorites, Viewings } from "./pages/Tenant";
import { Admin } from "./pages/Admin";
import { Notifications, Profile } from "./pages/Account";
import "./style.css";

function App() {
  const [route, setRoute] = useState(location.hash.slice(1) || "/");
  const [user, setUser] = useState(null);
  const [menu, setMenu] = useState(false);
  useEffect(() => {
    const f = () => {
      setRoute(location.hash.slice(1) || "/");
      setMenu(false);
    };
    window.addEventListener("hashchange", f);
    return () => window.removeEventListener("hashchange", f);
  }, []);
  useEffect(() => {
    api("/api/v1/session")
      .then(setUser)
      .catch(() => setUser(null));
  }, []);
  const logout = async () => {
    await api("/logout", { method: "POST" });
    setUser(null);
    go("/");
  };
  const [path, query = ""] = route.split("?");
  const detail = path.match(/^\/nha\/(\d+)$/);
  const edit = path.match(/^\/tin\/sua\/(\d+)$/);
  const photo = path.match(/^\/tin\/anh\/(\d+)$/);
  return (
    <>
      <header>
        <div className="header-inner">
          <a className="brand" href="#/">
            House Rental Finder
          </a>
          <button
            className="menu"
            onClick={() => setMenu(!menu)}
            aria-expanded={menu}
          >
            ☰ Menu
          </button>
          <nav className={menu ? "open" : ""} aria-label="Điều hướng chính">
            <a href="#/">Tìm nhà</a>
            {user?.role === "TENANT" && (
              <>
                <a href="#/yeu-thich">Yêu thích</a>
                <a href="#/lich">Lịch xem</a>
              </>
            )}
            {user?.role === "LANDLORD" && (
              <>
                <a href="#/tin">Tin của tôi</a>
                <a href="#/lich">Lịch nhận</a>
              </>
            )}
            {user?.role === "ADMIN" && <a href="#/quan-tri">Quản trị</a>}
            {user ? (
              <>
                <a href="#/thong-bao">Thông báo</a>
                <a href="#/ho-so">{user.name}</a>
                <button className="link" onClick={logout}>
                  Đăng xuất
                </button>
              </>
            ) : (
              <>
                <a href="#/dang-nhap">Đăng nhập</a>
                <a href="#/dang-ky">Đăng ký</a>
              </>
            )}
          </nav>
        </div>
      </header>
      <main>
        {path === "/" ? (
          <Listings user={user} />
        ) : detail ? (
          <Detail id={detail[1]} user={user} />
        ) : path === "/dang-nhap" ? (
          <Auth onLogin={setUser} />
        ) : path === "/dang-ky" ? (
          <Auth register onLogin={setUser} />
        ) : path === "/tin" ? (
          <Mine />
        ) : path === "/tin/moi" ? (
          <ListingEditor />
        ) : edit ? (
          <ListingEditor id={edit[1]} />
        ) : photo ? (
          <Photos id={photo[1]} />
        ) : path === "/yeu-thich" ? (
          <Favorites />
        ) : path === "/lich" ? (
          <Viewings user={user} />
        ) : path === "/quan-tri" ? (
          <Admin />
        ) : path === "/thong-bao" ? (
          <Notifications />
        ) : path === "/ho-so" ? (
          <Profile user={user} setUser={setUser} />
        ) : (
          <section>
            <h1>Không tìm thấy trang</h1>
            <a href="#/">Về trang chủ</a>
          </section>
        )}
      </main>
      <footer>House Rental Finder · Tìm một nơi phù hợp với bạn</footer>
    </>
  );
}

createRoot(document.getElementById("root")).render(<App />);
