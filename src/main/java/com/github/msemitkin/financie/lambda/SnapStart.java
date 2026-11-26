package com.github.msemitkin.financie.lambda;

final class SnapStart {
    private SnapStart() {
    }

    /**
     * True while Lambda initializes the function to take a SnapStart snapshot.
     * Work done at this point is captured in the snapshot and not repeated on restore.
     */
    static boolean isSnapshotInit() {
        return "snap-start".equals(System.getenv("AWS_LAMBDA_INITIALIZATION_TYPE"));
    }
}
