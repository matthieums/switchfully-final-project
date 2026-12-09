export interface Module {}

export interface ModuleResponse {
  id: number;
  name: string;
}

export interface ModuleCreateRequest {
  name: string;
}

export interface ModuleCreatedResponse {
  id: number;
  name: string;
}
