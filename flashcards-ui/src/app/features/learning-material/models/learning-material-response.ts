import { LearningMaterialStatus } from "./learning-material-status.type";

export interface LearningMaterialResponse {
    id: number;
    status: LearningMaterialStatus;
    failureReason: string | null;
    
    summary: string;
    title: string;
    thumbnailUrl: string | null;

    learningLanguageCode: string;
    nativeLanguageCode: string;

    updatedAt: string;

    flashcardCount: number;

    voiceAudioUrl?: string | null;
}
