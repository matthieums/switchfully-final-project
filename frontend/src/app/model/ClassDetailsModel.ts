import { Coach } from './CoachModel';
import { Student } from './StudentModel';

export interface ClassDetailsModel {
  id: number;
  name: string;
  courseId: number | null;
  students: Student[];
  coaches: Coach[];
}
