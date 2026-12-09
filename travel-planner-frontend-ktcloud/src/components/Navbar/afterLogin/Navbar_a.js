// 로그인 후 상단 네비게이션 바 컴포넌트 - 로고, 검색, 사용자 메뉴를 표시
import { useNavigate } from "react-router-dom";
import LogOutButton from "./LogoutButton";

const Navbar = () => {
  const navigate = useNavigate();
  return (
    <header className="sticky top-0 z-30 w-full border-b bg-white/90 backdrop-blur">
      <div className="mx-auto flex h-16 w-full max-w-6xl items-center justify-between px-4">
        <div className="flex items-center gap-3">
          <button
            type="button"
            className="rounded-full bg-gray-900 px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:opacity-90"
            onClick={() => navigate("/main/plan")}
          >
            Home
          </button>
          <span className="text-sm font-semibold text-gray-800"></span>
        </div>


        <div className="flex items-center gap-3">
          <button
            type="button"
            className="rounded-full px-4 py-2 text-sm font-semibold text-gray-800 transition hover:bg-gray-100"
            onClick={() => navigate("/user/qualityReviewerAward")}
          >
            
          </button>
          <button
            type="button"
            className="rounded-full px-4 py-2 text-sm font-semibold text-gray-800 transition hover:bg-gray-100"
            onClick={() => navigate("/user/userInfo")}
          >
          </button>
          <button
            type="button"
            className="rounded-full px-4 py-2 text-sm font-semibold text-gray-800 transition hover:bg-gray-100"
            onClick={() => navigate("/album/regist")}
          >
            
          </button>
          <LogOutButton />
        </div>
      </div>
    </header>
  );
};

export default Navbar;
