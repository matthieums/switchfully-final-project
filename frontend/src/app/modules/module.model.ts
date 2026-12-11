import { SubmoduleOverview } from '../submodules/submodule.model';

export interface Module {}

export interface ModuleResponse {
  id: number;
  name: string;
}

export interface ModuleWithSubModulesResponse {
  id: number;
  name: string;
  submodules: SubmoduleOverview[];
}

export interface ModuleCreateRequest {
  name: string;
}

export interface ModuleRequest {
  name: string;
}

export interface ModuleCreatedResponse {
  id: number;
  name: string;
}
