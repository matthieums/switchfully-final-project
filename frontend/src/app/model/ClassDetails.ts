import { CoachDetails } from "./CoachDetails";
import { StudentDetails } from "./StudentDetails";

export interface ClassDetails {
  id: number;
  name: string;
  courseId: number | null;
  students: StudentDetails[];
  coaches: CoachDetails[];
}
