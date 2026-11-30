import { StudyDirection } from "../../study/models/study-direction/study-direction.type";

export interface QuizResultResponse {
    sessionId: number;
    correctAnswers: number;
    totalQuestions: number;
    percentage: number;
    studyDirection: StudyDirection;
    questionLimit: number | null;
}
