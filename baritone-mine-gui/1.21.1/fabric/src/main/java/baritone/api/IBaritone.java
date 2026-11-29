package baritone.api;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.process.IMineProcess;
public interface IBaritone {
    IMineProcess getMineProcess();
    IPathingBehavior getPathingBehavior();
}
