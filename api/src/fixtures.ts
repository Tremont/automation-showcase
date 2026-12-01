import { test as base, expect } from "@playwright/test";
import { PostsClient } from "./clients/posts-client";

export const test = base.extend<{ posts: PostsClient }>({
  posts: async ({ request }, use) => {
    await use(new PostsClient(request));
  },
});

export { expect };
