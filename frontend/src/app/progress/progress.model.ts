export interface ProgressCounts {
  totalCodelabs: number;
  completedCodelabs: number;
}

export interface LmsTableOfContentsResponse {
  courseName: string;
  progressCounts: ProgressCounts;
  modules: LmsTableOfContentsModulesResponse[];
}

export interface LmsTableOfContentsModulesResponse {
  id: number;
  name: string;
  progressCounts: ProgressCounts;
  subModules: LmsTableOfContentsSubModuleResponse[];
}

export interface LmsTableOfContentsSubModuleResponse {
  id: number;
  name: string;
  progressCounts: ProgressCounts;
}
