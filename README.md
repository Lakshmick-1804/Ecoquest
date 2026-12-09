# EcoQuest — 2D Environmental Adventure

EcoQuest is an environmental game in which you explore threatened habitats, make
decisions that protect them, complete missions, earn eco-points and unlock
achievements. Four worlds combine real-time action with planning puzzles:
cleaning a river, restoring a forest, protecting a coastline and powering a
community with clean energy.

---

## 1. Controls

| Key / Input | Action |
|-------------|--------|
| **Enter** / **Start Game** (instruction screen) | Start the selected mission after reading the instructions |
| **Esc** / **Back** (instruction screen) | Return to World Selection |
| **W A S D** or arrow keys | Move the player (River Rescue) |
| **E** | Interact, collect or use the nearby object (River Rescue) |
| **I** | Open or close the inventory (River Rescue) |
| **Esc** | Pause or resume during timed gameplay (River Rescue, Energy Guardians) |
| **R** (while paused in River Rescue) | Restart the current mission |
| **M** (while paused in River Rescue) | Quit to the main menu |
| **Mouse** (Forest Guardian) | Select a tool and left-click a board tile; right-click removes a placed feature |
| **Mouse** (Coastal Guardians) | Select a measure and left-click a coastal zone; right-click removes it and refunds its cost |
| **Mouse** (Energy Guardians) | Click a source chip to assign it to a district; click the selected chip again to remove it |

In River Rescue, the nearest interactive object is highlighted with a prompt
such as "Press E to collect River Trash". Forest Guardian, Coastal Guardians and
Energy Guardians are played with the mouse and show whether each move is valid,
how much budget remains and how close you are to the goal.

---

## 2. How a game session flows

1. **Welcome** → **Registration**: enter a name or play as a guest. Returning
   names restore their saved progress.
2. **Main Menu**: Play Missions, How to Play, Achievements, Settings, Save/Load
   and Quit.
3. **World Selection**: choose from four environments. Each completed mission
   unlocks the next one.
4. **Instructions**: every world opens an instruction screen first. The mission
   and its timer do **not** start until you press **Start Game** (or Enter).
5. **Gameplay**:
   - **River Rescue** is a timed character-action mission.
   - **Forest Guardian** is an untimed, two-stage strategy board.
   - **Coastal Guardians** is an untimed budget-and-risk planning puzzle.
   - **Energy Guardians** is a timed energy allocation puzzle.
6. **Mission Results**: see your score, eco-points earned, health summary and
   any newly unlocked achievements, then choose Next, Retry, World Map or Menu.
   Finishing all four worlds for the first time shows a **Congratulations**
   screen. Next and Retry return to the instruction screen; restarting from the
   pause menu takes you straight back into the mission.

### What you see on screen

**River Rescue**

- Level name, countdown timer and total eco-points
- Health bar and mission score
- Objectives panel with progress and bonus objectives
- Inventory capacity indicator
- Minimap showing terrain, station markers and your position
- Context prompts, mission messages and control hints
- Pause and inventory overlays

**Forest Guardian**

- Stage title and two-stage campaign progress
- Restoration Points (RP) total, remaining RP and an RP bar
- Biodiversity and ecosystem health
- Tool buttons with RP costs and a permanent legend
- A live objective checklist with progress values
- Hover tile information with the exact reason a move is valid or invalid
- A rules overlay, stage briefing and campaign result

**Coastal Guardians**

- Protected-zone progress, coastal health bar and an 18-point budget meter
- Six coastal zone cards with risk descriptions and accepted measures
- A measure palette showing budget costs and health bonuses
- A zone inspector on hover, Reset Plan and Submit Plan buttons, and feedback
  explaining every decision

**Energy Guardians**

- A 180-second planning timer, 12-point budget meter and environmental impact limit (maximum 4)
- Four district rows showing demand, preferred source (+1 supply bonus) and a live supply bar
- Source cards: Solar ×2, Wind ×2, Hydro ×1, Geothermal ×1
- Reset Plan and Submit Plan buttons, and a pause overlay (Esc)

---

## 3. The four environments

| # | World | How it plays | Goal |
|---|-------|--------------|------|
| 1 | **River Rescue** | A timed, 180-second action world. A river cuts the map in half and a bridge is the only crossing. Collect trash and plastic from both banks and deposit each type at the matching recycling station. Dark grey is trash and orange is plastic, everywhere in the game. | Deposit 6 trash and 5 plastic. Bonus: collect the cleaning tool. |
| 2 | **Forest Guardian** | An untimed 9×6 strategy board with two stages and one currency: Restoration Points (RP). Plant pine, oak and willow on matching soil, keep trees spaced apart, restore damaged land, create water and place connected habitats. | Complete both restoration stages within your RP budget, reaching the biodiversity and ecosystem-health goals. |
| 3 | **Coastal Guardians** | An untimed planning puzzle. Spend a shared 18-point budget to match protective measures to six threatened coastal zones. | Protect at least 5 of 6 zones and reach 70% coastal health. |
| 4 | **Energy Guardians** | A timed, 180-second allocation puzzle. Assign scarce Solar, Wind, Hydro and Geothermal cards across four districts within a 12-point budget and an impact cap of 4. | Meet all 4 district demands within budget with impact of 4 or less. |

### River Rescue tips

- Water blocks walking, so use the bridge to reach the other bank.
- Press **E** beside River Trash (dark grey, T) or Plastic Waste (orange, P) to pick it up.
- Carry each item to the station with the same colour and letter, then press **E**.
- Each station only accepts its own waste type. A wrong deposit wastes time and lowers river health.
- Your inventory holds 8 items, so deposit regularly. You cannot pick anything up when it is full.
- The golden Cleaning Tool is optional and worth bonus score. It does not need to be deposited.
- You lose if river health reaches zero or time runs out before the required deposits are done.

### Forest Guardian rules

- **Pine** needs Dry Soil and costs 3 RP.
- **Oak** needs Rich Soil and costs 4 RP.
- **Willow** needs Wet Soil, costs 4 RP and must be within 2 tiles of water.
- Trees need a one-tile gap (orthogonally) from every other tree.
- **Habitats** cost 4 RP and need 2 trees within 2 tiles and water within 3 tiles.
- **Create Water** costs 3 RP on an empty tile that is not water or rock.
- **Restore** costs 3 RP on Damaged Land; restored soil becomes Rich Soil.
- Rock, existing water, occupied tiles and mismatched soil cannot be planted.
- Stage 1 has a 30 RP budget and Stage 2 has 55 RP. RP can never go below zero.
- Right-click removes a tree, habitat or created water source for a partial refund.
- There is no timer and no fail state. Restart a stage if your plan gets stuck.

### Coastal Guardians rules

- Each zone card names a risk and the measures that solve it. A measure only works on its listed zones.
- Each zone holds one measure. A placement is blocked if it costs more than your remaining budget.
- You cannot afford every zone, so decide which five give the strongest coast.
- Coastal health starts at 25 and rises with every protected zone.
- Press **Submit Plan** when both goals are met. There is no timer and no fail state, and you can reset and replan as often as you like.

### Energy Guardians rules

- Each district holds one source. Source cards are limited.
- Solar and Wind are cheap with no environmental impact. Hydro is powerful but costs 4 and adds 2 impact. Geothermal costs 4 with 1 impact.
- Assigning a source costs its budget value even if the district is still short.
- A district's preferred source gives +1 supply there.
- Demand is met only when the district's supply is at least its demand.
- Total spending must stay within 12 and impact must be 4 or less.
- There is more than one valid plan. Start with the scarce Hydro and Geothermal cards, then balance the rest.
- You lose if the planning clock reaches zero before a valid plan is submitted.

---

## 4. Scoring, penalties and achievements

**River Rescue**
- +10 for River Trash, +12 for Plastic Waste, +20 for the Cleaning Tool.
- +15 for every correct deposit, and each deposit also heals 2 river health.
- Completing all required objectives adds **2 points per remaining second**.
- Wrong stations waste time and reduce river health.
- A failed mission still awards half of your accumulated score as eco-points.

**Forest Guardian**
- Score combines ecosystem health, biodiversity, trees planted, habitats, restored land and created water.
- Biodiversity rewards all three species, habitats, created water and connected habitats.

**Coastal Guardians**
- +100 per protected zone, +2 per health point, +8 per unspent budget point, and a +100 completion bonus.
- Removing a measure refunds its full cost, so experimenting is free.

**Energy Guardians**
- +100 per district demand met, +8 per surplus supply and +10 per unspent budget point.
- +150 completion bonus, and up to +40 for low environmental impact.

### Achievements (8 in total)

| Achievement | How to earn it |
|-------------|----------------|
| First Steps | Complete your first mission |
| River Guardian | Complete River Rescue |
| Forest Friend | Complete Forest Guardian |
| Coastal Guardian | Complete Coastal Guardians |
| Energy Hero | Complete Energy Guardians |
| Eco Champion | Complete all four environments |
| Eco Legend | Earn 300 or more points in a single mission |
| Pristine Performance | Finish a mission at full health |

---

## 5. Saving and settings

- Your progress is saved per player name and **auto-saves after each mission**.
  You can also save and load manually from the Main Menu.
- Saved progress includes your name, eco-points, completed and unlocked levels,
  best scores, journey completion stats, display settings and achievements.
- **Settings** let you show or hide the minimap and the control hints.
