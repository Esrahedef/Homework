
import pandas as pd

# ─────────────────────────────────────────────
# 1. LOAD DATA
# ─────────────────────────────────────────────
train_df = pd.read_csv("FishtrainDATA.csv")
test_df  = pd.read_csv("FishtestDATA.csv")

train_df.columns = [c.strip() for c in train_df.columns]
test_df.columns  = [c.strip() for c in test_df.columns]

FEATURES = ["Weight", "Length1", "Length2", "Length3", "Height", "Width"]
TARGET   = "Species"

# ─────────────────────────────────────────────
# 2. ENCODING: Species → integer
# ─────────────────────────────────────────────
classes = list(train_df[TARGET].unique())
classes.sort()                                      # deterministik, alfabetik sıra

class_to_int = {c: i for i, c in enumerate(classes)}
int_to_class = {i: c for c, i in class_to_int.items()}

train_df[TARGET] = train_df[TARGET].map(class_to_int)
test_df[TARGET]  = test_df[TARGET].map(class_to_int)

def df_to_arrays(df):
    X = df[FEATURES].values.tolist()
    y = df[TARGET].values.tolist()
    return X, y

X_train_full, y_train_full = df_to_arrays(train_df)
X_test,       y_test       = df_to_arrays(test_df)

# ─────────────────────────────────────────────
# 3. YARDIMCI FONKSİYONLAR
# ─────────────────────────────────────────────

def class_counts(labels):
    counts = {}
    for lbl in labels:
        counts[lbl] = counts.get(lbl, 0) + 1
    return counts

def gini_impurity(labels):
    n = len(labels)
    if n == 0:
        return 0.0
    counts = class_counts(labels)
    impurity = 1.0
    for lbl in counts:
        prob = counts[lbl] / n
        impurity -= prob * prob
    return impurity

def info_gain(left_labels, right_labels, current_impurity):
    n = len(left_labels) + len(right_labels)
    if n == 0:
        return 0.0
    p = len(left_labels) / n
    return current_impurity - p * gini_impurity(left_labels) - (1 - p) * gini_impurity(right_labels)

def partition(rows, labels, col, threshold):
    left_rows,  left_labels  = [], []
    right_rows, right_labels = [], []
    for row, lbl in zip(rows, labels):
        if row[col] <= threshold:
            left_rows.append(row)
            left_labels.append(lbl)
        else:
            right_rows.append(row)
            right_labels.append(lbl)
    return left_rows, left_labels, right_rows, right_labels

# ─────────────────────────────────────────────
# 4. EN İYİ BÖLME NOKTASI
# ─────────────────────────────────────────────

def best_split(rows, labels):
   
    best_gain = 0.0
    best_col  = None
    best_thr  = None
    current_gini = gini_impurity(labels)
    n_features   = len(rows[0])

    for col in range(n_features):
        values     = sorted(set(row[col] for row in rows))
        thresholds = [(values[i] + values[i + 1]) / 2
                      for i in range(len(values) - 1)]

        for thr in thresholds:
            left_rows, left_labels, right_rows, right_labels = \
                partition(rows, labels, col, thr)

            if len(left_labels) == 0 or len(right_labels) == 0:
                continue

            gain = info_gain(left_labels, right_labels, current_gini)

            if gain > best_gain:
                best_gain = gain
                best_col  = col
                best_thr  = thr

    return best_gain, best_col, best_thr

# ─────────────────────────────────────────────
# 5. KARAR AĞACI DÜĞÜM SINIFLARI
# ─────────────────────────────────────────────

class Leaf:
    def __init__(self, labels):
        self.counts     = class_counts(labels)
        self.prediction = max(self.counts, key=lambda k: self.counts[k])

class DecisionNode:
    def __init__(self, col, threshold, left, right):
        self.col       = col
        self.threshold = threshold
        self.left      = left
        self.right     = right

# ─────────────────────────────────────────────
# 6. AĞAÇ OLUŞTURMA
# ─────────────────────────────────────────────

def build_tree(rows, labels, max_depth=10, min_samples=2, depth=0):
   
    gain, col, thr = best_split(rows, labels)

    if gain == 0 or depth >= max_depth or len(labels) < min_samples:
        return Leaf(labels)

    left_rows, left_labels, right_rows, right_labels = \
        partition(rows, labels, col, thr)

    left_branch  = build_tree(left_rows,  left_labels,  max_depth, min_samples, depth + 1)
    right_branch = build_tree(right_rows, right_labels, max_depth, min_samples, depth + 1)

    return DecisionNode(col, thr, left_branch, right_branch)

# ─────────────────────────────────────────────
# 7. TAHMİN
# ─────────────────────────────────────────────

def predict_one(node, row):
    if isinstance(node, Leaf):
        return node.prediction
    if row[node.col] <= node.threshold:
        return predict_one(node.left, row)
    else:
        return predict_one(node.right, row)

def predict(tree, rows):
    return [predict_one(tree, row) for row in rows]

# ─────────────────────────────────────────────
# 8. CONFUSION MATRIX
# ─────────────────────────────────────────────

def confusion_matrix(y_true, y_pred, n_classes):
    
    cm = [[0] * n_classes for _ in range(n_classes)]
    for true, pred in zip(y_true, y_pred):
        cm[true][pred] += 1
    return cm

def print_confusion_matrix(cm, class_names):
    print("\nConfusion Matrix:")
    header = f"{'':>12}" + "".join(f"{c:>12}" for c in class_names)
    print(header)
    for i, row in enumerate(cm):
        row_str = f"{class_names[i]:>12}" + "".join(f"{v:>12}" for v in row)
        print(row_str)

# ─────────────────────────────────────────────
# 9. METRİKLER (confusion matrix'ten elle)
# ─────────────────────────────────────────────

def compute_metrics(cm, n_classes):
   
    total   = sum(sum(row) for row in cm)
    correct = sum(cm[i][i] for i in range(n_classes))
    accuracy = correct / total if total > 0 else 0.0

    per_class = {}
    for i in range(n_classes):
        tp = cm[i][i]
        fp = sum(cm[j][i] for j in range(n_classes)) - tp   # sütun toplamı - TP
        fn = sum(cm[i][j] for j in range(n_classes)) - tp   # satır toplamı - TP
        tn = total - tp - fp - fn

        precision = tp / (tp + fp) if (tp + fp) > 0 else 0.0
        recall    = tp / (tp + fn) if (tp + fn) > 0 else 0.0
        f1        = (2 * precision * recall) / (precision + recall) \
                    if (precision + recall) > 0 else 0.0

        per_class[i] = {
            "precision": precision, "recall": recall, "f1": f1,
            "tp": tp, "fp": fp, "fn": fn, "tn": tn
        }

    macro_precision = sum(per_class[i]["precision"] for i in range(n_classes)) / n_classes
    macro_recall    = sum(per_class[i]["recall"]    for i in range(n_classes)) / n_classes
    macro_f1        = sum(per_class[i]["f1"]        for i in range(n_classes)) / n_classes

    return {
        "accuracy":        accuracy,
        "macro_precision": macro_precision,
        "macro_recall":    macro_recall,
        "macro_f1":        macro_f1,
        "per_class":       per_class,
    }

# ─────────────────────────────────────────────
# 10. 10-FOLD CROSS VALIDATION
# ─────────────────────────────────────────────

def k_fold_cross_validation(X, y, k=10, max_depth=10, min_samples=2, seed=42):

    import random
    n       = len(X)
    indices = list(range(n))
    random.seed(seed)
    random.shuffle(indices)

    # Fold'ları oluştur
    fold_size = n // k
    folds     = []
    for i in range(k):
        start = i * fold_size
        end   = start + fold_size if i < k - 1 else n   # son fold kalanları alır
        folds.append(indices[start:end])

    n_classes    = len(classes)
    fold_metrics = []
    all_cm       = [[0] * n_classes for _ in range(n_classes)]

    print(f"\n{'='*65}")
    print(f"  10-FOLD CROSS VALIDATION")
    print(f"{'='*65}")

    for fold_idx in range(k):
        # Test fold'u seç, geri kalanlar train
        test_idx  = folds[fold_idx]
        train_idx = []
        for j in range(k):
            if j != fold_idx:
                train_idx.extend(folds[j])

        X_tr = [X[i] for i in train_idx]
        y_tr = [y[i] for i in train_idx]
        X_te = [X[i] for i in test_idx]
        y_te = [y[i] for i in test_idx]

        tree  = build_tree(X_tr, y_tr, max_depth=max_depth, min_samples=min_samples)
        preds = predict(tree, X_te)

        cm = confusion_matrix(y_te, preds, n_classes)
        for r in range(n_classes):
            for c in range(n_classes):
                all_cm[r][c] += cm[r][c]

        m = compute_metrics(cm, n_classes)
        fold_metrics.append(m)

        print(f"Fold {fold_idx+1:>2} | "
              f"Acc: {m['accuracy']:.4f} | "
              f"F1: {m['macro_f1']:.4f} | "
              f"Prec: {m['macro_precision']:.4f} | "
              f"Recall: {m['macro_recall']:.4f}")

    avg_acc  = sum(m["accuracy"]        for m in fold_metrics) / k
    avg_f1   = sum(m["macro_f1"]        for m in fold_metrics) / k
    avg_prec = sum(m["macro_precision"] for m in fold_metrics) / k
    avg_rec  = sum(m["macro_recall"]    for m in fold_metrics) / k

    print(f"\n{'─'*65}")
    print(f"AVERAGE    | "
          f"Acc: {avg_acc:.4f} | "
          f"F1: {avg_f1:.4f} | "
          f"Prec: {avg_prec:.4f} | "
          f"Recall: {avg_rec:.4f}")
    print(f"{'='*65}")

    return all_cm, fold_metrics, avg_acc, avg_f1, avg_prec, avg_rec

# ─────────────────────────────────────────────
# 11. FİNAL MODEL (tüm train → test seti)
# ─────────────────────────────────────────────

def run_final_model(X_train, y_train, X_test, y_test):
    print("\n" + "=" * 65)
    print("  FINAL MODEL — Trained on Full Train Set, Tested on Test Set")
    print("=" * 65)

    tree  = build_tree(X_train, y_train, max_depth=10, min_samples=2)
    preds = predict(tree, X_test)

    n_classes  = len(classes)
    cm         = confusion_matrix(y_test, preds, n_classes)
    class_names = [int_to_class[i] for i in range(n_classes)]

    print_confusion_matrix(cm, class_names)

    m = compute_metrics(cm, n_classes)

    print(f"\n{'─'*65}")
    print(f"Overall Accuracy : {m['accuracy']:.4f}")
    print(f"Macro Precision  : {m['macro_precision']:.4f}")
    print(f"Macro Recall     : {m['macro_recall']:.4f}")
    print(f"Macro F1-Score   : {m['macro_f1']:.4f}")

    print(f"\n{'─'*65}")
    print(f"{'Class':<15} {'Precision':>10} {'Recall':>10} {'F1':>10} "
          f"{'TP':>6} {'FP':>6} {'FN':>6} {'TN':>6}")
    print(f"{'─'*65}")
    for i in range(n_classes):
        pc = m["per_class"][i]
        print(f"{class_names[i]:<15} "
              f"{pc['precision']:>10.4f} {pc['recall']:>10.4f} {pc['f1']:>10.4f} "
              f"{pc['tp']:>6} {pc['fp']:>6} {pc['fn']:>6} {pc['tn']:>6}")

    print(f"\n{'─'*65}")
    print("Prediction Table — Test Set (tüm satırlar):")
    print(f"{'#':<5} {'Actual':<15} {'Predicted':<15} {'Correct?'}")
    print(f"{'─'*45}")
    for i in range(len(y_test)):
        actual    = int_to_class[y_test[i]]
        predicted = int_to_class[preds[i]]
        correct   = "✓" if actual == predicted else "✗"
        print(f"{i+1:<5} {actual:<15} {predicted:<15} {correct}")

    return tree, preds, cm, m

# ─────────────────────────────────────────────
# 12. MAIN
# ─────────────────────────────────────────────

if __name__ == "__main__":
    print("=" * 65)
    print("  Fish Type Classification — Decision Tree from Scratch")
    print("=" * 65)
    print(f"Training samples : {len(X_train_full)}")
    print(f"Test samples     : {len(X_test)}")
    print(f"Classes          : {classes}")
    print(f"Class encoding   : {class_to_int}")

    cv_cm, fold_metrics, avg_acc, avg_f1, avg_prec, avg_rec = \
        k_fold_cross_validation(
            X_train_full, y_train_full,
            k=10, max_depth=10, min_samples=2
        )

    tree, preds, cm, metrics = run_final_model(
        X_train_full, y_train_full, X_test, y_test
    )

    print("\nDone!")