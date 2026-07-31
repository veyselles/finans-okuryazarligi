import { apiClient } from "./client";
import type {
  RegisterRequest,
  LoginRequest,
  LoginResponse,
  UserResponse,
  WalletResponse,
  InstrumentResponse,
  HistoricalPriceResponse,
  PortfolioResponse,
  TransactionRequest,
  TransactionResponse,
  ChallengeResponse,
  ChallengeProgressResponse,
  UserChallengeResponse,
  LevelResponse,
  CurrencyCode,
  QuizResponse,
  QuizSubmitRequest,
  UserQuizResultResponse,
  FriendResponse,
} from "@/types";

// ─────────────────────────────────────────────────────────────
// Bu dosya, backend'de gerçekten var olan tüm endpoint'leri sarar.
// Backend'e yeni endpoint eklendikçe bu dosyaya yenisini ekle.
// ─────────────────────────────────────────────────────────────

// ---- Auth / User ----

// POST /api/users/register
export async function registerUser(payload: RegisterRequest): Promise<string> {
  const res = await apiClient.post<string>("/api/users/register", payload);
  return res.data;
}

// POST /api/users/login
export async function loginUser(payload: LoginRequest): Promise<LoginResponse> {
  const res = await apiClient.post<LoginResponse>("/api/users/login", payload);
  return res.data;
}

// GET /api/users/{id}
export async function getUserProfile(userId: number): Promise<UserResponse> {
  const res = await apiClient.get<UserResponse>(`/api/users/${userId}`);
  return res.data;
}

// ---- Wallet ----

// GET /api/wallets/{userId}?currency=TRY
export async function getWallet(
  userId: number,
  currency: CurrencyCode = "TRY"
): Promise<WalletResponse> {
  const res = await apiClient.get<WalletResponse>(`/api/wallets/${userId}`, {
    params: { currency },
  });
  return res.data;
}

// ---- Instruments ----

// GET /api/instruments
export async function getInstruments(): Promise<InstrumentResponse[]> {
  const res = await apiClient.get<InstrumentResponse[]>("/api/instruments");
  return res.data;
}

// GET /api/instruments/{id}
export async function getInstrument(id: number): Promise<InstrumentResponse> {
  const res = await apiClient.get<InstrumentResponse>(`/api/instruments/${id}`);
  return res.data;
}

export async function getInstrumentHistory(id: number): Promise<HistoricalPriceResponse[]> {
  const res = await apiClient.get<HistoricalPriceResponse[]>(`/api/instruments/${id}/history`);
  return res.data;
}

// ---- Portfolio ----

// GET /api/portfolio/{userId}
export async function getPortfolio(userId: number): Promise<PortfolioResponse[]> {
  const res = await apiClient.get<PortfolioResponse[]>(`/api/portfolio/${userId}`);
  return res.data;
}

// ---- Trade ----

// POST /trade/buy
export async function buyInstrument(payload: TransactionRequest): Promise<string> {
  const res = await apiClient.post<string>("/trade/buy", payload);
  return res.data;
}

// POST /trade/sell
export async function sellInstrument(payload: TransactionRequest): Promise<string> {
  const res = await apiClient.post<string>("/trade/sell", payload);
  return res.data;
}

// ---- Transactions ----

// GET /api/transactions/{userId}
export async function getTransactions(userId: number): Promise<TransactionResponse[]> {
  const res = await apiClient.get<TransactionResponse[]>(`/api/transactions/${userId}`);
  return res.data;
}

// ---- Challenges ----

// GET /api/challenges
export async function getAllChallenges(): Promise<ChallengeResponse[]> {
  const res = await apiClient.get<ChallengeResponse[]>("/api/challenges");
  return res.data;
}

// GET /api/challenges/mine?userId=
export async function getMyChallenges(userId: number): Promise<UserChallengeResponse[]> {
  const res = await apiClient.get<UserChallengeResponse[]>("/api/challenges/mine", {
    params: { userId },
  });
  return res.data;
}

// POST /api/challenges/{challengeId}/accept?userId=
export async function acceptChallenge(challengeId: number, userId: number): Promise<string> {
  const res = await apiClient.post<string>(
    `/api/challenges/${challengeId}/accept`,
    null,
    { params: { userId } }
  );
  return res.data;
}

// POST /api/challenges/{challengeId}/complete?userId=
export async function completeChallenge(challengeId: number, userId: number): Promise<string> {
  const res = await apiClient.post<string>(
    `/api/challenges/${challengeId}/complete`,
    null,
    { params: { userId } }
  );
  return res.data;
}

// GET /api/challenges/{challengeId}/progress?userId=
// Kullanıcının görev şartını (sistem tarafından, gerçek verilerle) ne kadar sağladığını döner.
export async function getChallengeProgress(
  challengeId: number,
  userId: number
): Promise<ChallengeProgressResponse> {
  const res = await apiClient.get<ChallengeProgressResponse>(
    `/api/challenges/${challengeId}/progress`,
    { params: { userId } }
  );
  return res.data;
}

// ---- Market ----

// POST /api/market/update-prices
export async function updateMarketPrices(): Promise<string> {
  const res = await apiClient.post<string>("/api/market/update-prices");
  return res.data;
}

// ---- Levels ----

// GET /api/levels
export async function getAllLevels(): Promise<import("@/types").LevelResponse[]> {
  const res = await apiClient.get<import("@/types").LevelResponse[]>("/api/levels");
  return res.data;
}






// POST /api/users/{userId}/xp
export async function addXpToUser(userId: number, xpPoints: number): Promise<UserResponse> {
  const res = await apiClient.post<UserResponse>(`/api/users/${userId}/add-xp`, null, {
    params: { xpPoints },
  });
  return res.data;
}

// GET /api/quizzes
// userId verilirse backend, kullanıcıya günlük atanan (en fazla 3) quiz'i döner.
export async function getAllQuizzes(userId?: number): Promise<QuizResponse[]> {
  const res = await apiClient.get<QuizResponse[]>("/api/quizzes", {
    params: userId != null ? { userId } : undefined,
  });
  return res.data;
}

// POST /api/quizzes/submit
export async function submitQuizResult(payload: QuizSubmitRequest): Promise<QuizResponse> {
  const res = await apiClient.post<QuizResponse>("/api/quizzes/submit", payload);
  return res.data;
}

export async function getMyQuizResults(userId: number): Promise<UserQuizResultResponse[]> {
  const res = await apiClient.get<UserQuizResultResponse[]>("/api/quizzes/results", {
    params: { userId },
  });
  return res.data;
}

// ---- Friends (UserFriend) ----

// GET /api/friends?userId=
export async function getFriends(userId: number): Promise<import("@/types").UserFriendResponse[]> {
  const res = await apiClient.get<import("@/types").UserFriendResponse[]>(`/api/friends`, { params: { userId } });
  return res.data;
}

// POST /api/friends/request?senderId=&receiverEmail=
export async function sendFriendRequestByEmail(senderId: number, receiverEmail: string): Promise<string> {
  const res = await apiClient.post<string>(`/api/friends/request`, null, { params: { senderId, receiverEmail } });
  return res.data;
}

// POST /api/friends/request?senderId=&receiverUsername=
export async function sendFriendRequestByUsername(senderId: number, receiverUsername: string): Promise<string> {
  const res = await apiClient.post<string>(`/api/friends/request`, null, { params: { senderId, receiverUsername } });
  return res.data;
}

// Send friend request by receiverId
export async function sendFriendRequestById(senderId: number, receiverId: number): Promise<string> {
  const res = await apiClient.post<string>(`/api/friends/request`, null, { params: { senderId, receiverId } });
  return res.data;
}

// PUT /api/friends/respond?userId=&senderId=
export async function acceptFriendRequest(userId: number, senderId: number): Promise<string> {
  const res = await apiClient.put<string>(`/api/friends/respond`, null, { params: { userId, senderId } });
  return res.data;
}

// ---- Watchlist / Favorites ----
export async function getWatchlist(userId: number) {
  const res = await apiClient.get<import("@/types").WatchlistResponse[]>('/api/watchlist', { params: { userId } });
  return res.data;
}

export async function addToWatchlist(payload: import("@/types").WatchlistRequest) {
  const res = await apiClient.post<string>('/api/watchlist', payload);
  return res.data;
}

export async function removeFromWatchlist(payload: import("@/types").WatchlistRequest) {
  const res = await apiClient.delete<string>('/api/watchlist', { data: payload });
  return res.data;
}

// ---- Bildirimler (Notifications) ----
import type { NotificationResponse, LimitOrderRequest, LimitOrderResponse, DailyQuizStatusResponse, DailyQuizSubmitRequest } from "@/types";

// GET /api/notifications?userId=
export async function getNotifications(userId: number): Promise<NotificationResponse[]> {
  const res = await apiClient.get<NotificationResponse[]>("/api/notifications", { params: { userId } });
  return res.data;
}

// GET /api/notifications/unread-count?userId=
export async function getUnreadNotificationCount(userId: number): Promise<number> {
  const res = await apiClient.get<{ count: number }>("/api/notifications/unread-count", { params: { userId } });
  return res.data.count;
}

// PUT /api/notifications/{id}/read?userId=
export async function markNotificationAsRead(notificationId: number, userId: number): Promise<string> {
  const res = await apiClient.put<string>(`/api/notifications/${notificationId}/read`, null, { params: { userId } });
  return res.data;
}

// PUT /api/notifications/read-all?userId=
export async function markAllNotificationsAsRead(userId: number): Promise<string> {
  const res = await apiClient.put<string>("/api/notifications/read-all", null, { params: { userId } });
  return res.data;
}

// ---- Limit Emirler (Limit Orders) ----

// POST /api/limit-orders
export async function createLimitOrder(payload: LimitOrderRequest): Promise<LimitOrderResponse> {
  const res = await apiClient.post<LimitOrderResponse>("/api/limit-orders", payload);
  return res.data;
}

// GET /api/limit-orders?userId=
export async function getLimitOrders(userId: number): Promise<LimitOrderResponse[]> {
  const res = await apiClient.get<LimitOrderResponse[]>("/api/limit-orders", { params: { userId } });
  return res.data;
}

// DELETE /api/limit-orders/{id}?userId=
export async function cancelLimitOrder(orderId: number, userId: number): Promise<string> {
  const res = await apiClient.delete<string>(`/api/limit-orders/${orderId}`, { params: { userId } });
  return res.data;
}

// ---- Günlük Quiz Oturumları (2 x 3 = 6 soru/gün) ----

// GET /api/quizzes/daily-status?userId=
export async function getDailyQuizStatus(userId: number): Promise<DailyQuizStatusResponse> {
  const res = await apiClient.get<DailyQuizStatusResponse>("/api/quizzes/daily-status", { params: { userId } });
  return res.data;
}

// POST /api/quizzes/daily-session/submit
export async function submitDailyQuizSession(payload: DailyQuizSubmitRequest): Promise<DailyQuizStatusResponse> {
  const res = await apiClient.post<DailyQuizStatusResponse>("/api/quizzes/daily-session/submit", payload);
  return res.data;
}
