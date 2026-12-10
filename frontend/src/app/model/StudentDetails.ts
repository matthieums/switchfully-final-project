import { ClassSummary } from "./ClassSummary";

export interface StudentDetails {
  id: number;
  firstname: string;
  lastname: string;
  displayName: string;
  email: string;
  lmsClass: ClassSummary | null;
}
