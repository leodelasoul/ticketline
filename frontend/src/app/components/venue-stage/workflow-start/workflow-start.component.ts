import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { VenueStageWorkflowService } from '../../../services/venue-stage-workflow.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-workflow-start',
  templateUrl: './workflow-start.component.html',
  styleUrls: ['./workflow-start.component.scss'],
  standalone: true,
  imports: [CommonModule],
})
export class WorkflowStartComponent {
  constructor(
    private router: Router,
    private workflowService: VenueStageWorkflowService
  ) {}

  startWorkflow(): void {
    this.workflowService.startWorkflow();
    this.router.navigate(['/venue/create'], { queryParams: { workflow: 'true' } });
  }

  cancel(): void {
    this.router.navigate(['/venue']);
  }
}
