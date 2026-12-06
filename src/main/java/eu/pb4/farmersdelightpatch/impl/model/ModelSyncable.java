package eu.pb4.farmersdelightpatch.impl.model;

/**
 * Implemented (through Mixin) by block entities whose inventory is shown by a virtual entity model.
 */
public interface ModelSyncable {
    /**
     * Pushes the current inventory to the model, if one is attached.
     */
    void fdPatch$syncModel();
}
