import { CourseRef } from './CourseDetails';

export interface ClassSummary {
  id: number;
  name: string;
  course: CourseRef | null;
}
