import client from "./client";

export const sendChatMessage = async (message) => {
  const response = await client.post("/api/chat/travel", {
    message: message,
  });
  // 백엔드: ChatResponseDTO { speech, places }
  return response.data;
};

export const createAutoPlan = async (message) => {
  const response = await client.post("/api/chat/auto-plan", {
    message,
  });
  // ✅ 이제 백엔드가 PlannerResponse 하나를 바로 내려줌
  // { plannerNo, userid, plannerStartDate, plannerEndDate, plannerTitle }
  return response.data;
};

