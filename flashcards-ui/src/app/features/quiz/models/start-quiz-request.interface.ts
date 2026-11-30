import { StudyDirection } from "../../study/models/study-direction/study-direction.type";

export interface StartQuizRequest {
    studyDirection: StudyDirection,
    questionLimit: number | null;
}