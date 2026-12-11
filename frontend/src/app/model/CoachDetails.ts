import { ClassSummary } from "./ClassSummary";

export interface CoachDetails {
  id: number;
  firstname: string;
  lastname: string;
  displayName: string;
  email: string;
  lmsClasses: ClassSummary[];
}
