export class ChallengeService {
  private static STORAGE_KEY = "foyy_daily_quizzes";

  // Şuanlık çalışabilir iki manuel challenge
  static getActiveChallenges() {
    return [
      { id: 1, title: "İlk Yatırım", description: "Herhangi bir hisseden en az 1 adet satın al.", rewardXP: 50 },
      { id: 2, title: "Sosyal Kelebek", description: "Platformda 1 arkadaş ekle.", rewardXP: 20 }
    ];
  }

  // Kullanıcının günlük 2 quiz hakkı olup olmadığını kontrol eder
  static canTakeQuiz(userId: number): boolean {
    const data = JSON.parse(localStorage.getItem(this.STORAGE_KEY) || "{}");
    const today = new Date().toISOString().split("T")[0];

    if (!data[userId] || data[userId].date !== today) {
      // Yeni gün, hakları sıfırla
      localStorage.setItem(this.STORAGE_KEY, JSON.stringify({ 
        ...data, 
        [userId]: { date: today, count: 0 } 
      }));
      return true;
    }

    return data[userId].count < 2;
  }

  // Quiz çözüldüğünde sayacı artırır
  static recordQuizAttempt(userId: number) {
    const data = JSON.parse(localStorage.getItem(this.STORAGE_KEY) || "{}");
    const today = new Date().toISOString().split("T")[0];
    
    if (data[userId] && data[userId].date === today) {
      data[userId].count += 1;
    } else {
      data[userId] = { date: today, count: 1 };
    }
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(data));
  }

  // Kalan hakkı getirir
  static getRemainingQuizzes(userId: number): number {
    const data = JSON.parse(localStorage.getItem(this.STORAGE_KEY) || "{}");
    const today = new Date().toISOString().split("T")[0];

    if (!data[userId] || data[userId].date !== today) {
      return 2;
    }
    return Math.max(0, 2 - data[userId].count);
  }
}