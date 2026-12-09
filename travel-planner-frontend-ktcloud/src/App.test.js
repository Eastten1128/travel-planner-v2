import client from "./api/client";
import { createAutoPlan, sendChatMessage } from "./api/chat";

jest.mock("./api/client", () => ({ post: jest.fn() }));

test.each([
  [sendChatMessage, "/api/chat/travel"],
  [createAutoPlan, "/api/chat/auto-plan"],
])("sends the message through the authenticated API client", async (send, path) => {
  client.post.mockResolvedValue({ data: { speech: "여행" } });
  expect(await send("서울")).toEqual({ speech: "여행" });
  expect(client.post).toHaveBeenCalledWith(path, { message: "서울" });
});
