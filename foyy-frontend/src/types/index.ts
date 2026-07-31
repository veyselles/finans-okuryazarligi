// ─────────────────────────────────────────────────────────────
// Backend'deki (com.domain.model.enums / dto) sınıflarının birebir
// TypeScript karşılığı. Backend'de bir alan/enum değişirse burası
// da güncellenmelidir.
// ─────────────────────────────────────────────────────────────

// ---- Enums ----
export type CurrencyCode = "TRY" | "USD";
export type InstrumentType = "STOCK" | "CRYPTO";
export type Difficulty = "EASY" | "MEDIUM" | "HARD";
export type ChallengeStatus = "ACCEPTED" | "COMPLETED" | "FAILED";
export type TransactionType = "BUY" | "SELL";

// ---- Auth ----
export interface RegisterRequest {
  firstName: string;
  lastName: string;
  birthDate: string; // ISO date (yyyy-MM-dd)
  email: string;
  password: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  username: string;
  token?: string; // JWT token (added when backend issues one)
}

// ---- User ----
export interface UserResponse {
  id: number;
  firstName: string;
  lastName: string;
  username: string;
  birthDate: string;
  email: string;
  literacyScore: number;
  xpPoints: number;
  levelId: number | null;
  createdAt: string;
}

// ---- Wallet ----
export interface WalletResponse {
  id: number;
  currencyCode: CurrencyCode;
  balance: number;
  lastUpdated: string;
}

// ---- Instrument ----
export interface InstrumentResponse {
  id: number;
  name: string;
  symbol: string;
  instrumentType: InstrumentType;
  currentPrice: number;
  lastPriceUpdate: string | null;
  changePercent?: number; // relative change percentage for UI (optional)
}

export interface HistoricalPriceResponse {
  priceTimestamp: string;
  openPrice: number;
  highPrice: number;
  lowPrice: number;
  closePrice: number;
  volume: number;
}

// ---- Portfolio ----
export interface PortfolioResponse {
  userId: number;
  instrumentId: number;
  quantity: number;
  averageCost: number;
  lastUpdated: string;
}

// ---- Transaction ----
export interface TransactionRequest {
  userId: number;
  instrumentId: number;
  quantity: number;
}

export interface TransactionResponse {
  id: number;
  userId: number;
  instrumentId: number;
  transactionType: TransactionType;
  quantity: number;
  price: number;
  totalAmount: number;
  transactionDate: string;
}

// ---- Challenge ----
export type ChallengeCriteriaType =
  | "NONE"
  | "FIRST_PURCHASE"
  | "DISTINCT_INSTRUMENT_TYPES"
  | "MONTHLY_EARNINGS"
  | "FRIEND_INVITES"
  | "QUIZ_CATEGORIES_COMPLETED";

export interface ChallengeResponse {
  id: number;
  title: string;
  description: string;
  difficulty: Difficulty;
  rewardAmount: number;
  rewardXp: number;
  startAt?: string | null;
  endAt?: string | null;
  creatorId?: number | null;
  criteriaType?: ChallengeCriteriaType;
  targetValue?: number | null;
}

export interface ChallengeProgressResponse {
  challengeId: number;
  criteriaType: ChallengeCriteriaType;
  currentValue: number;
  targetValue: number;
  completed: boolean;
}

export interface UserChallengeResponse {
  userId: number;
  challengeId: number;
  status: ChallengeStatus;
  acceptedAt: string;
  completedAt: string | null;
}

// ---- Level ----
export interface LevelResponse {
  id: number;
  levelNumber: number;
  requiredXp: number;
  levelName: string;
}

// ---- Local (frontend-only) ----
export interface LocalSession {
  userId: number | null;
  email: string;
  username?: string;
  firstName: string;
  lastName: string;
  token?: string | null;
}

// Backend hataları artık tutarlı olarak { "message": "..." } JSON'ı döner
// (bkz. GlobalExceptionHandler). Bazı endpoint'ler (register/buy/sell başarı
// mesajları gibi) düz string döner; extractErrorMessage ikisini de karşılar.
export interface ApiErrorBody {
  message: string;
}

// ---- Quiz Tipleri ----
export interface QuizOptionResponse {
  id: number;
  label: string;
  optionText: string;
}

export interface QuizQuestionResponse {
  id: number;
  quizId: number | null;
  questionText: string;
  description?: string | null;
  options?: QuizOptionResponse[];
}

export interface QuizResponse {
  id: number;
  title: string;
  description: string;
  category?: string;
  rewardBalance?: number;
  rewardScore?: number;
  rewardXp: number;
  active?: boolean;
  questions: QuizQuestionResponse[];
}

export interface QuizAnswerRequest {
  questionId: number;
  selectedOptionIndex: number;
}

export interface QuizSubmitRequest {
  userId: number;
  quizId: number;
  score?: number;
  answers?: QuizAnswerRequest[];
}

export interface UserQuizResultResponse {
  quizId: number | null;
  quizTitle: string | null;
  scorePercentage: number;
  completedAt: string | null;
}

// ---- Arkadaşlık Tipleri ----
export type FriendStatus = "PENDING" | "ACCEPTED" | "BLOCKED";

export interface FriendResponse {
  friendId: number;
  firstName: string;
  lastName: string;
  xpPoints: number;
  status: FriendStatus;
}

// ---- Watchlist / Favorites ----
export interface WatchlistRequest {
  userId: number;
  instrumentName?: string;
  instrumentId?: number;
}

export interface WatchlistResponse {
  id: number;
  userId: number;
  instrumentName?: string | null;
  instrumentId?: number | null;
  addedAt: string;
}

// ---- UserFriend / Social ----
export interface UserFriendResponse {
  userId: number;
  userUsername: string;
  friendId: number;
  friendUsername: string;
  status: "PENDING" | "ACCEPTED" | "BLOCKED";
  createdAt: string;
}

// ---- Notifications ----
export interface NotificationResponse {
  id: number;
  userId: number;
  title: string;
  message: string;
  isRead: boolean;
  createdAt: string;
}

// ---- Limit Orders ----
export type OrderStatus = "PENDING" | "PARTIAL" | "COMPLETED" | "CANCELLED";

export interface LimitOrderRequest {
  userId: number;
  instrumentId: number;
  orderType: TransactionType;
  targetPrice: number;
  quantity: number;
}

export interface LimitOrderResponse {
  id: number;
  userId: number;
  instrumentId: number;
  instrumentName: string;
  instrumentSymbol: string;
  orderType: TransactionType;
  targetPrice: number;
  quantity: number;
  filledQuantity: number;
  currentPrice: number | null;
  status: OrderStatus;
  createdAt: string;
}

// ---- Günlük Quiz Oturumları (2 oturum x 3 soru = 6 soru/gün) ----
export interface DailyQuizSessionResponse {
  sessionNumber: number;
  completed: boolean;
  correctCount: number;
  totalQuestions: number;
  xpEarned: number;
  completedAt: string | null;
  questions: QuizQuestionResponse[];
}

export interface DailyQuizStatusResponse {
  sessions: DailyQuizSessionResponse[];
  totalQuestionsToday: number;
  totalAnsweredToday: number;
  totalCorrectToday: number;
  totalXpEarnedToday: number;
  allSessionsCompleted: boolean;
}

export interface DailyQuizSubmitRequest {
  userId: number;
  sessionNumber: number;
  answers: QuizAnswerRequest[];
}