import { CodelabResponse } from '../service/codelabService';

export interface SubmoduleOverview {
  subModuleId: number;
  name: string;
}

export interface SubmoduleIncludeCodelabsResponse {
  id: number;
  name: string;
  codelabs: CodelabResponse[];
}

export interface SubmoduleResponse {
  id: number;
  name: string;
}

export interface ListSubmoduleOverview {
  subModules: SubmoduleOverview[];
}

export interface ListSubmodule {
  subModules: SubmoduleResponse[];
}

export interface CreateSubmoduleRequest {
  name: string;
}

export interface CreateSubmoduleResponse {
  subModuleId: number;
  moduleId: number;
  name: string;
}

export interface UpdateSubmoduleResponse {
  oldName: string;
  updatedName: string;
}

export interface UpdateSubmoduleRequest {
  newName: string;
}


