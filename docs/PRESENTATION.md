# Simple English presentation (中文提示)

1. “This is an eMoney front-end prototype. It demonstrates customer and operations workflows.”（这是前端原型，演示客户和运营流程。）
2. “I moved the original page into a Vite project and separated the HTML entry, styles, and application code.”（说明工程结构变化。）
3. “Node.js runs the development tools. pnpm manages packages in this environment. We do not have a backend.”（说明 Node.js 和包管理工具用途，不把它说成后端。）
4. “I fixed customer wallet separation, escalation after the third failed payout, and bank records after a successful status check.”（讲三项业务修复。）
5. “The finance dashboard uses Chart.js to summarize simulated payout amounts by status.”（讲图表。）
6. “Eight business rule tests passed, and the production build completed. I also checked customer withdrawal, finance payout and reconciliation, compliance reports, and the admin page in the browser.”（讲真实验证结果。）
7. “All payment responses, balances, and bank records are simulated in this browser prototype. It is not connected to a real bank or database.”（说明限制。）

## Demo order

Open one browser tab and keep the tab open so session state is shared. Start as Customer, show the RM 5 rejection and a valid withdrawal. Log out, choose Finance Officer, disburse P-1001, then run reconciliation. Log out and open Compliance Officer reports and System Administrator user management. Use Reset demo data between repeated rehearsals if you want to restore the seed state.
