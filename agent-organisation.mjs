export const AGENT_ORGANISATION_VERSION = '0.1.0';

const departments = [
  ['software-development','Software Development','Architecture, implementation and code review'],
  ['astrology-research','Astrology Research','KP and Vedic systems remain separate; calculation provenance required'],
  ['numerology-research','Numerology Research','Pythagorean, Chaldean, Indian, Lo Shu and Gematria profiles'],
  ['ui-ux','UI/UX Design','Responsive Android tablet and phone experience'],
  ['quality-assurance','Quality Assurance','Unit, integration, regression and emulator verification'],
  ['security-privacy','Security and Privacy','Local encryption, consent, permissions and audit'],
  ['database-data','Database and Data','Schema, migrations, integrity and recovery'],
  ['devops-build','Build and DevOps','GitHub Actions, APK build and release evidence'],
  ['research-validation','Research and Validation','Primary-source traceability and independent comparisons'],
  ['documentation','Documentation','User guides, technical records and change logs']
];

export function getAgentOrganisation() {
  return {
    version: AGENT_ORGANISATION_VERSION,
    governance: {
      owner: 'user',
      coordinator: { id: 'arya-coordinator', name: 'Arya', role: 'Chief AI Coordinator', status: 'conceptual_not_connected', execution: 'not_available_in_app' },
      approvalRequiredFor: ['production-deployment','destructive-data-change','permission-escalation','external-publication','paid-service','sensitive-data-access'],
      transparency: ['profile','department','capabilities','model-and-provider','tool-permissions','task-history','reports','errors-and-recovery','usage-and-cost','approval-and-audit-history'],
      executionPolicy: 'No specialist agent is represented as active until a real model, tools, permissions, task runner and auditable execution are connected.'
    },
    departments: departments.map(([id, name, responsibility]) => ({
      id, name, responsibility,
      status: 'planned',
      agents: [{
        id: id + '-lead',
        name: name + ' Specialist',
        designation: 'Department Specialist',
        status: 'not_connected',
        model: null,
        provider: null,
        tools: [],
        permissions: [],
        capabilities: [],
        taskHistory: 'not_available',
        reports: 'not_available',
        usageAndCost: 'not_available',
        execution: 'pending'
      }]
    }))
  };
}

export function validateAgentTaskRequest(body = {}) {
  const allowed = new Set(departments.map(([id]) => id));
  if (typeof body.departmentId !== 'string' || !allowed.has(body.departmentId)) {
    return { ok: false, error: 'A known departmentId is required.' };
  }
  if (typeof body.title !== 'string' || !body.title.trim() || body.title.trim().length > 160) {
    return { ok: false, error: 'Task title must contain 1 to 160 characters.' };
  }
  if (typeof body.description !== 'string' || !body.description.trim() || body.description.trim().length > 4000) {
    return { ok: false, error: 'Task description must contain 1 to 4000 characters.' };
  }
  return {
    ok: true,
    task: {
      departmentId: body.departmentId,
      title: body.title.trim(),
      description: body.description.trim(),
      status: 'awaiting_coordinator_assignment',
      execution: 'not_started',
      approval: 'not_requested'
    }
  };
}
