import { CoachDetails } from './CoachDetails';
import { StudentDetails } from './StudentDetails';
import { ClassMember } from './ClassMember';

export interface ClassSummary {
  id: number;
  name: string;
  courseId: number | null;
}
