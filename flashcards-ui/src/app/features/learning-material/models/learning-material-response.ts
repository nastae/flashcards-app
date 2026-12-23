import { LearningMaterialStatus } from "./learning-material-status.type";

export interface LearningMaterialResponse {
    id: number;
    status: LearningMaterialStatus;
    title: string;
    learningLanguageCode: string;
    nativeLanguageCode: string;
}
