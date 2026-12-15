import { LearningMaterialStatus } from "./learning-material-status.type";

export interface LearningMaterialResponse {
    id: number;
    status: LearningMaterialStatus;
}
