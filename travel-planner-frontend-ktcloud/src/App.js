import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import './App.css';

import PlannerDetailPage from "./pages/planner/PlannerDetailPage";
import PlannerListPage from "./pages/planner/PlannerListPage";
import GuestHomePage from "./pages/home/GuestHomePage";
import AdditionalInfoPage from "./pages/auth/AdditionalInfoPage";
import LoginErrorPage from "./pages/auth/LoginErrorPage";
import TravelChatPage from "./pages/chat/TravelChatPage";



function App() {


  return (

      <Router>
        <Routes>
          <Route path="/" element={<GuestHomePage />} />
          <Route path="/main_b" element={<GuestHomePage />} />
          <Route path="/main_a" element={<PlannerListPage />} />
          <Route path="/main/plan" element={<PlannerListPage />} />
          <Route path="/main/plan/detail/:plannerNo" element={<PlannerDetailPage />} />
          <Route path="/additional-info" element={<AdditionalInfoPage />} />
          <Route path="/loginError" element={<LoginErrorPage />} />
          <Route path="/chat" element={<TravelChatPage />} />
        </Routes>
      </Router>

  );
}

export default App;
