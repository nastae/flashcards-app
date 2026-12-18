import { ActiveQuizResponse } from "../../quiz/models/active-quiz-response.interface";

export interface GroupResponse {
  id: number;
  name: string;
  nativeLanguageCode: string;
  learningLanguageCode: string;
  activeFlashcardCount: number;
  activeQuiz: ActiveQuizResponse

  nativeToLearningQuestionCount: number;
  nativeToLearningAnswerCount: number;
  learningToNativeQuestionCount: number;
  learningToNativeAnswerCount: number;

  lastStudiedAt: string | null;

  isPublic: boolean;
}
