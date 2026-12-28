# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""A curve through given marks that never runs past one (a monotone piecewise cubic after Fritsch and Carlson): numpy alone, so that the
build needs nothing else (used by tools/broad.py and tools/pole_rig.py)."""

import numpy as np


class Monotone:
    """at: the marks' places, onward; table: a number or a row of numbers at each."""

    def __init__(self, at, table):
        self.at, self.table = np.asarray(at, float), np.asarray(table, float)
        flat = self.table.reshape(len(self.at), -1)
        self.slope = np.stack([self._slopes(self.at, flat[:, i]) for i in range(flat.shape[1])], 1).reshape(self.table.shape)

    @staticmethod
    def _slopes(x, y):
        h = np.diff(x)
        m = np.diff(y) / h
        if len(x) == 2:
            return np.array([m[0], m[0]])
        d = np.zeros(len(x))
        for k in range(1, len(x) - 1):
            if m[k - 1] * m[k] > 0.0:
                a, b = 2.0 * h[k] + h[k - 1], h[k] + 2.0 * h[k - 1]
                d[k] = (a + b) / (a / m[k - 1] + b / m[k])

        def end(h0, h1, m0, m1):
            v = ((2.0 * h0 + h1) * m0 - h0 * m1) / (h0 + h1)
            if np.sign(v) != np.sign(m0):
                return 0.0
            return 3.0 * m0 if np.sign(m0) != np.sign(m1) and abs(v) > 3.0 * abs(m0) else v

        d[0], d[-1] = end(h[0], h[1], m[0], m[1]), end(h[-1], h[-2], m[-1], m[-2])
        return d

    def __call__(self, t):
        k = int(np.clip(np.searchsorted(self.at, t, side="right") - 1, 0, len(self.at) - 2))
        h = self.at[k + 1] - self.at[k]
        u = (t - self.at[k]) / h
        return (self.table[k] * (1 + 2 * u) * (1 - u) ** 2 + self.slope[k] * h * u * (1 - u) ** 2
                + self.table[k + 1] * u * u * (3 - 2 * u) + self.slope[k + 1] * h * u * u * (u - 1))
