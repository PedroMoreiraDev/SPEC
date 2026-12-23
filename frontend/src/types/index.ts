export type CefrLevel = 'A1' | 'A2' | 'B1' | 'B2' | 'C1' | 'C2';
export type UserRole = 'ROLE_STUDENT' | 'ROLE_TEACHER' | 'ROLE_ADMIN';

export interface UserSummary {
  id: string;
  email: string;
  fullName: string;
  role: UserRole;
  currentCefrLevel: CefrLevel;
  dailyGoalMinutes: number;
  currentStreakDays: number;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
  user: UserSummary;
}

export type StepType =
  | 'INPUT_LISTENING'
  | 'INPUT_READING'
  | 'COMPREHENSION'
  | 'CHUNKS'
  | 'LISTENING_BLANKS'
  | 'PRACTICE'
  | 'ROLEPLAY'
  | 'PRODUCTION';

export interface LessonStep {
  id: string;
  stepType: StepType;
  stepOrder: number;
  title: string;
  contentText: string;
  audioAssetUrl?: string;
  payload: Record<string, any>;
}

export interface LessonDetail {
  id: string;
  title: string;
  contextScenario: string;
  estimatedDurationMin: number;
  sortOrder: number;
  moduleTitle?: string;
  courseTitle?: string;
  steps: LessonStep[];
}

export type SrsRating = 'AGAIN' | 'HARD' | 'GOOD' | 'EASY';
export type SrsState = 'NEW' | 'LEARNING' | 'REVIEW' | 'RELEARNING';

export interface SrsCard {
  id: string;
  expression: string;
  translationPt: string;
  contextSentence: string;
  audioUrl?: string;
  notes?: string;
  stability: number;
  difficulty: number;
  scheduledDays: number;
  reps: number;
  state: SrsState;
  nextReviewAt: string;
}

export interface SrsStats {
  dueCardsCount: number;
  totalCardsCount: number;
}

export type ScenarioType = 'FREE_CHAT' | 'SCENARIO_SIMULATION' | 'LESSON_PRACTICE';
export type SenderType = 'STUDENT' | 'AI_TUTOR';

export interface PedagogicalFeedback {
  status?: string;
  praise?: string;
  original_segment?: string;
  suggested_segment?: string;
  explanation_pt?: string;
  error_category?: string;
}

export interface ExtractedVocab {
  expression: string;
  context: string;
  translation_pt: string;
}

export interface TutorMessage {
  id: string;
  senderType: SenderType;
  content: string;
  audioUrl?: string;
  pedagogicalFeedback?: PedagogicalFeedback;
  createdAt: string;
}

export interface TutorSession {
  id: string;
  scenarioType: ScenarioType;
  topic: string;
  targetCefr: CefrLevel;
  startedAt: string;
  endedAt?: string;
  messages: TutorMessage[];
}

export interface TutorInteractionResponse {
  messageId: string;
  studentTranscript?: string;
  spokenResponse: string;
  audioUrl: string;
  pedagogicalFeedback?: PedagogicalFeedback;
  extractedVocabulary?: ExtractedVocab[];
  createdAt: string;
}

export interface AiStatusResponse {
  provider: string;
  configured: boolean;
  llmModel: string;
  sttModel: string;
  ttsModel: string;
  defaultVoice: string;
  cachedAudioClips: number;
}

export interface VocabularyChunk {
  expression: string;
  translationPt: string;
  contextSentence: string;
  explanation?: string;
  notes?: string;
}

export interface ImmersionExercise {
  id: string;
  question: string;
  options: string[];
  correctOptionIndex: number;
  explanation: string;
}

export interface ImmersionContent {
  id: string;
  topic: string;
  title: string;
  cefrLevel: CefrLevel;
  readTimeMinutes: number;
  summary: string;
  paragraphs: string[];
  youtubeVideoId?: string;
  highlightedVocabulary: VocabularyChunk[];
  exercises: ImmersionExercise[];
  poweredByAi?: boolean;
}

export interface L1TrapCorrection {
  portugles: string;
  naturalEnglish: string;
  explanationPtBr: string;
}

export interface LinguisticFeedback {
  communicativeIntent: number;
  linguisticAccuracy: number;
  pragmaticAppropriateness: number;
  overallScore: number;
  demonstratedCefr: string;
  passed: boolean;
  poweredByAi: boolean;
  coachSummaryPtBr: string;
  strengths: string[];
  l1TrapsDetected: L1TrapCorrection[];
  upgradedVersion: string;
}

export interface DailyGoalProgress {
  dailyGoalMinutes: number;
  todayStudiedMinutes: number;
  remainingMinutes: number;
  progressPercentage: number;
  isGoalAchieved: boolean;
  currentStreakDays: number;
  longestStreakDays: number;
  lastStudiedDate?: string;
}

export type PlannedActivityType =
  | 'SRS_REVIEW'
  | 'LESSON'
  | 'MISTAKE_DRILL'
  | 'SPEAKING_SIMULATION'
  | 'MULTIPLE_CHOICE'
  | 'CLOZE'
  | 'SYNTAX_RECONSTRUCTION'
  | 'OPEN_WRITING'
  | 'ORAL_CONVERSATION';

export interface PlannedActivity {
  id: string;
  activityType: PlannedActivityType;
  referenceId?: string;
  title: string;
  estimatedMinutes: number;
  actualMinutesStudied: number;
  priorityOrder: number;
  completed: boolean;
  completedAt?: string;
}

export interface LearningPlan {
  id: string;
  studentProfileId: string;
  planDate: string;
  focusObjective: string;
  estimatedTotalMinutes: number;
  completed: boolean;
  activities: PlannedActivity[];
}


