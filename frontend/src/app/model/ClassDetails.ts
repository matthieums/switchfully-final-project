import { ClassMember } from "./ClassMember";
import { CourseRef } from './CourseDetails';

export interface ClassDetails {
  id: number;
  name: string;
  course: CourseRef | null;
  students: ClassMember[];
  coaches: ClassMember[];
}
