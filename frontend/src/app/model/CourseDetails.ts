export interface CourseRef {
  id: number;
  name: string;
}

export interface CodelabSummary {
  id: number;
  name: string;
}

export interface SubmoduleDetails {
  id: number;
  name: string;
  codelabs: CodelabSummary[];
}

export interface ModuleDetails {
  id: number;
  name: string;
  submodules: SubmoduleDetails[];
}

export interface CourseDetails {
  id: number;
  name: string;
  modules: ModuleDetails[];
}
