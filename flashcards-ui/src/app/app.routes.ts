import { CreateLearningMaterialComponent } from './features/learning-material/pages/create-learning-material/create-learning-material.component';
import { Routes } from '@angular/router';
import { GroupCreate } from './features/groups/pages/group-create/group-create';
import { GroupList } from './features/groups/pages/group-list/group-list';
import { GroupView } from './features/groups/pages/group-view/group-view';
import { GroupEdit } from './features/groups/pages/group-edit/group-edit';
import { FlashcardCreate } from './features/flashcards/pages/flashcard-create/flashcard-create';
import { StudyList } from './features/study/pages/study-list/study-list';
import { StudySession } from './features/study/pages/study-session/study-session';
import { QuizSessionComponent } from './features/quiz/pages/quiz-session/quiz-session/quiz-session.component';

export const routes: Routes = [
    {
        path: 'groups',
        component: GroupList
    },
    {
        path: 'groups/create',
        loadComponent: () => import('./features/groups/pages/group-create/group-create')
            .then(m => m.GroupCreate)
    },
    {
        path: 'groups/:id',
        component: GroupView
    },
    {
        path: 'groups/:id/edit',
        component: GroupEdit
    },
    {
        path: '',
        redirectTo: 'study',
        pathMatch: 'full'
    },
    {
        path: 'groups/:id/flashcards/create',
        component: FlashcardCreate
    },
    // TODO: update to /groups/study
    {
        path: 'study',
        component: StudyList
    },
    // TODO: update to /groups/:id/study
    {
        path: 'study/:id',
        component: StudySession
    },
    {
        path: 'groups/:id/sessions/:sessionId/quiz',
        component: QuizSessionComponent
    },
    {
        path: 'create',
        loadComponent: () => import('./features/create/pages/create-options/create-options.component')
            .then(m => m.CreateOptionsComponent)
    },
    {
        path: 'learning-materials/create',
        loadComponent: () => import('./features/learning-material/pages/create-learning-material/create-learning-material.component')
            .then(m => m.CreateLearningMaterialComponent)
    },

    {
        path: 'learning-material/:id',
        loadComponent: () => import('./features/learning-material/pages/learning-material-detail/learning-material-detail.component')
            .then(m => m.LearningMaterialDetailComponent)
    },
    {
        path: 'my-learning',
        loadComponent: () => import('./features/my-learning/pages/my-learning/my-learning')
            .then(m => m.MyLearning)
    }
];
