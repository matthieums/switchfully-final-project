import { CoachDetails } from "./CoachDetails";
import { StudentDetails } from "./StudentDetails";
import { ClassMember } from "./ClassMember";

export interface ClassDetails {
  id: number;
  name: string;
  courseId: number | null;
  students: ClassMember[];
  coaches: ClassMember[];
}
