package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Comparator;

/**
 * מערכת הקרב של המשחק.
 * משתמשת ב-Queue לניהול תור הפעולות.
 */
public class BattleSystem {
    
    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;
    
    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;
        
        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }
    
    // ============================================================
    // TODO: ניהול תור פעולות (Queue Management)
    // ============================================================
    
    /**
     * TODO: מימוש queueAction
     * מוסיף פעולה לתור הפעולות.
     * 
     * @param action הפעולה להוספה
     * @throws InvalidActionException אם הקרב כבר הסתיים
     */
    public void queueAction(BattleAction action) throws InvalidActionException {
        // 1. בדוק שהקרב לא הסתיים
        // 2. הוסף את הפעולה לתור
        checkBattleEnd();
        actionQueue.add(action);
    }

    private void throwIfBattleEnded() throws InvalidActionException {
        checkBattleEnd();
        if (battleEnded) {
            throw new InvalidActionException("Battle ended", "Battle ended");
        }
    }
    /**
     * TODO: מימוש queuePlayerAction
     * יוצר ומוסיף פעולה של השחקן.
     * 
     * @param actionType סוג הפעולה
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerAction(BattleAction.ActionType actionType) 
            throws InvalidActionException {
        checkBattleEnd();
        queueAction(new BattleAction(player, enemy, actionType));
    }
    
    /**
     * TODO: מימוש queuePlayerItemAction
     * יוצר ומוסיף פעולה של שימוש בפריט.
     * 
     * @param itemName שם הפריט
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        // TODO: Implement this method
        throw new UnsupportedOperationException("Not implemented yet");
    }
    
    /**
     * TODO: מימוש generateEnemyAction
     * יוצר פעולה אקראית לאויב (AI פשוט).
     * - 60% התקפה רגילה
     * - 25% יכולת מיוחדת
     * - 15% הגנה
     * 
     * @return פעולת האויב
     */
    public BattleAction generateEnemyAction() {
        double randomAction = Math.random();
        if (randomAction <= 0.6) {
            return new BattleAction(player, enemy, BattleAction.ActionType.ATTACK);
        }
        if (randomAction <= 0.85) {
            return new BattleAction(player, enemy, BattleAction.ActionType.SPECIAL);
        }
        return new BattleAction(player, enemy, BattleAction.ActionType.DEFEND);
    }
    
    /**
     * TODO: מימוש processNextAction
     * מבצע את הפעולה הבאה בתור.
     * 
     * @return תיאור מה קרה, או null אם התור ריק
     */
    public String processNextAction() {
        // 1. בדוק שהתור לא ריק
        // 2. הוצא פעולה מהתור
        // 3. בצע את הפעולה לפי הסוג שלה
        // 4. בדוק אם הקרב הסתיים
        // 5. רשום ללוג והחזר תיאור
        if (actionQueue.isEmpty()) {
            return null;
        }
        checkBattleEnd();
        BattleAction action = actionQueue.remove();
        switch (action.getActionType()) {
            case ATTACK -> executeAttack(action.getActor(), action.getTarget());
            case SPECIAL -> executeSpecialAbility(action.getActor(), action.getTarget());
            case DEFEND -> executeDefend(action.getTarget());
            case USE_ITEM -> {
                try {
                    executeUseItem(action.getActor(), action.getItemName());
                } catch (ItemNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
            case FLEE -> executeFlee(action.getActor());
        }
        String desc = "Executed " + action.toString();
        battleLog.add(desc);
        return desc;
    }
    
    /**
     * TODO: מימוש processAllActions
     * מבצע את כל הפעולות בתור עד שהוא מתרוקן או שהקרב נגמר.
     * 
     * @return רשימה של כל התיאורים של מה שקרה
     */
    public ArrayList<String> processAllActions() {
        ArrayList<String> descriptions = new ArrayList<>();
        while (!actionQueue.isEmpty() && !isBattleEnded()) {
            descriptions.add(processNextAction());
        }
        return descriptions;
    }
    
    // ============================================================
    // TODO: ביצוע פעולות (Action Execution)
    // ============================================================
    
    /**
     * TODO: מימוש executeAttack
     * מבצע התקפה רגילה.
     * 
     * @param attacker התוקף
     * @param defender המותקף
     * @return הנזק שנגרם
     */
    private int executeAttack(Character attacker, Character defender) {
        int damage = attacker.calculateAttackDamage();
        defender.takeDamage(damage);
        return damage;
    }
    
    /**
     * TODO: מימוש executeSpecialAbility
     * מבצע יכולת מיוחדת.
     * 
     * @param actor המבצע
     * @param target היעד
     * @return true אם הצליח
     */
    private boolean executeSpecialAbility(Character actor, Character target) {
        return actor.useSpecialAbility(target);
    }
    
    /**
     * TODO: מימוש executeUseItem
     * משתמש בפריט.
     * 
     * @param actor המשתמש
     * @param itemName שם הפריט
     * @return true אם הצליח
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    private boolean executeUseItem(Character actor, String itemName) 
            throws ItemNotFoundException {
        // 1. חפש את הפריט במלאי
        // 2. אם זה Potion, השתמש בו
        // 3. הוסף לסטאק של פריטים אחרונים
        ArrayList<Item> inventory = actor.getInventory();
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                if (item instanceof Potion) {
                    ((Potion)item).use(actor);
                }
                actor.pushRecentlyUsed(item);
                return true;
            }
        }
        throw new ItemNotFoundException(itemName);
    }
    
    /**
     * TODO: מימוש executeDefend
     * מבצע פעולת הגנה - מפחית נזק בתור הבא ב-50%.
     * 
     * @param defender המגן
     */
    private void executeDefend(Character defender) {
        // רשום ללוג שהדמות מגינה
        logMessage(defender.getName() + " defended");
    }
    
    /**
     * TODO: מימוש executeFlee
     * מנסה לברוח מהקרב.
     * סיכוי הצלחה = 30% + (רמת שחקן - רמת אויב) * 5%
     * 
     * @param fleeing הבורח
     * @return true אם ההבריחה הצליחה
     */
    private boolean executeFlee(Character fleeing) {
        double odds = 0.3 + 0.05 * (enemy.getLevel() - player.getLevel());
        return Math.random() < odds;
    }
    
    // ============================================================
    // TODO: בדיקת סיום קרב
    // ============================================================
    
    /**
     * TODO: מימוש checkBattleEnd
     * בודק אם הקרב הסתיים וקובע מנצח.
     */
    private void checkBattleEnd() {
        // בדוק אם אחד הצדדים מת
        if (!player.isAlive()) {
            battleEnded = true;
            winner = enemy;
        }
        if (!enemy.isAlive()) {
            battleEnded = true;
            winner = player;
        }
    }
    
    // ============================================================
    // TODO: מיון פעולות לפי עדיפות (שימוש במחלקה אנונימית)
    // ============================================================
    
    /**
     * TODO: מימוש sortActionsByPriority
     * ממיין רשימת פעולות לפי עדיפות (גבוה לנמוך).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * 
     * @param actions רשימת הפעולות למיון
     */
    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        // צור Comparator<BattleAction> כמחלקה אנונימית
        // השתמש ב-actions.sort(comparator)
        Comparator<BattleAction> comparator = new Comparator<BattleAction>() {
            @Override
            public int compare(BattleAction o1, BattleAction o2) {
                return o2.getPriority() - o1.getPriority();
            }
        };
        actions.sort(comparator);
    }
    
    /**
     * TODO: מימוש getActionsFilteredBy
     * מסנן פעולות לפי תנאי מסוים.
     * השתמש בממשק פונקציונלי!
     * 
     * @param actions רשימת הפעולות
     * @param filter הפילטר (ממשק עם מתודת test)
     * @return רשימה מסוננת
     */
    public ArrayList<BattleAction> getActionsFilteredBy(
            ArrayList<BattleAction> actions, ActionFilter filter) {
        ArrayList<BattleAction> result = new ArrayList<>();
        for (BattleAction battleAction : actions) {
            if (filter.test(battleAction)) {
                result.add(battleAction);
            }
        }
        return result;
    }
    
    /**
     * ממשק פונקציונלי לסינון פעולות.
     */
    public interface ActionFilter {
        boolean test(BattleAction action);
    }
    
    // ============================================================
    // Utility Methods
    // ============================================================
    
    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println(message);
    }
    
    // Getters
    public Character getPlayer() {
        return player;
    }
    
    public Character getEnemy() {
        return enemy;
    }
    
    public boolean isBattleEnded() {
        return battleEnded;
    }
    
    public Character getWinner() {
        return winner;
    }
    
    public ArrayList<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }
    
    public int getQueueSize() {
        return actionQueue.size();
    }
    
    public boolean isQueueEmpty() {
        return actionQueue.isEmpty();
    }
}
