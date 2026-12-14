import { useEffect, useMemo, useState } from "react";
import {
  authenticate,
  createOrder,
  getOrder,
  getOrders,
  getProducts,
} from "./api.js";

const CART_KEY = "zivora-cart";
const USER_KEY = "zivora-user";
const TOKEN_KEY = "zivora-token";
const money = new Intl.NumberFormat("en-IN", {
  style: "currency",
  currency: "INR",
  maximumFractionDigits: 0,
});

function readStorage(key, fallback) {
  try {
    const value = localStorage.getItem(key);
    return value ? JSON.parse(value) : fallback;
  } catch (error) {
    console.error(`Unable to read ${key} from local storage.`, error);
    return fallback;
  }
}

function currentRoute() {
  const [path = "/", query = ""] = window.location.hash.slice(1).split("?");
  return { path: path || "/", params: new URLSearchParams(query) };
}

function App() {
  const [route, setRoute] = useState(currentRoute);
  const [products, setProducts] = useState([]);
  const [catalogError, setCatalogError] = useState("");
  const [cart, setCart] = useState(() => readStorage(CART_KEY, []));
  const [orders, setOrders] = useState([]);
  const [ordersError, setOrdersError] = useState("");
  const [orderDetails, setOrderDetails] = useState(null);
  const [orderError, setOrderError] = useState("");
  const [token, setToken] = useState(() => sessionStorage.getItem(TOKEN_KEY) || "");
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(sessionStorage.getItem(USER_KEY) || "null");
    } catch (error) {
      console.error("Unable to read the current session.", error);
      return null;
    }
  });
  const [notice, setNotice] = useState("");

  useEffect(() => {
    const updateRoute = () => setRoute(currentRoute());
    window.addEventListener("hashchange", updateRoute);
    return () => window.removeEventListener("hashchange", updateRoute);
  }, []);

  useEffect(() => {
    const controller = new AbortController();
    getProducts(controller.signal)
      .then(setProducts)
      .catch((error) => {
        if (error.name !== "AbortError") {
          setCatalogError(error.message);
        }
      });
    return () => controller.abort();
  }, []);

  useEffect(() => {
    localStorage.setItem(CART_KEY, JSON.stringify(cart));
  }, [cart]);

  useEffect(() => {
    if (!token) {
      setOrders([]);
      setOrdersError("");
      return undefined;
    }

    const controller = new AbortController();
    setOrdersError("");
    getOrders(token, controller.signal)
      .then(setOrders)
      .catch((error) => {
        if (error.name !== "AbortError") {
          setOrdersError(error.message);
        }
      });
    return () => controller.abort();
  }, [token]);

  useEffect(() => {
    if (!notice) return undefined;
    const timer = window.setTimeout(() => setNotice(""), 3000);
    return () => window.clearTimeout(timer);
  }, [notice]);

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: "smooth" });
  }, [route.path]);

  const routeProduct = route.path.match(/^\/product\/([^/]+)$/);
  const routeOrder = route.path.match(/^\/order\/([^/]+)$/);
  const orderNumber = routeOrder ? routeOrder[1] : null;

  useEffect(() => {
    if (!orderNumber) {
      setOrderDetails(null);
      setOrderError("");
      return undefined;
    }

    const cachedOrder = orders.find((order) => order.orderNumber === orderNumber);
    if (cachedOrder) {
      setOrderDetails(cachedOrder);
      setOrderError("");
      return undefined;
    }

    if (!token) {
      setOrderDetails(null);
      setOrderError("Sign in to view this order.");
      return undefined;
    }

    const controller = new AbortController();
    setOrderDetails(null);
    setOrderError("");
    getOrder(orderNumber, token, controller.signal)
      .then(setOrderDetails)
      .catch((error) => {
        if (error.name !== "AbortError") {
          setOrderError(error.message);
        }
      });
    return () => controller.abort();
  }, [orderNumber, orders, token]);

  const cartCount = cart.reduce((total, item) => total + item.quantity, 0);
  const cartLines = useMemo(
    () =>
      cart
        .map((item) => ({
          ...item,
          product: products.find((product) => product.id === item.productId),
        }))
        .filter((item) => item.product),
    [cart, products],
  );
  const cartTotal = cartLines.reduce(
    (total, item) => total + item.product.price * item.quantity,
    0,
  );

  function navigate(path) {
    window.location.hash = path;
  }

  function addToCart(product, size = "M") {
    setCart((items) => {
      const existing = items.find(
        (item) => item.productId === product.id && item.size === size,
      );
      if (existing) {
        return items.map((item) =>
          item === existing ? { ...item, quantity: item.quantity + 1 } : item,
        );
      }
      return [...items, { productId: product.id, size, quantity: 1 }];
    });
    setNotice(`${product.name} added to your bag.`);
  }

  function updateQuantity(productId, size, quantity) {
    setCart((items) =>
      quantity < 1
        ? items.filter((item) => item.productId !== productId || item.size !== size)
        : items.map((item) =>
            item.productId === productId && item.size === size
              ? { ...item, quantity }
              : item,
          ),
    );
  }

  async function submitAuth(mode, values) {
    const response = await authenticate(mode, values);
    sessionStorage.setItem(TOKEN_KEY, response.jwt);
    setToken(response.jwt);
    const nextUser = {
      fullName: values.fullName || values.email.split("@")[0],
      email: values.email,
    };
    sessionStorage.setItem(USER_KEY, JSON.stringify(nextUser));
    setUser(nextUser);
    setNotice(mode === "signup" ? "Welcome to Zivora." : "You’re signed in.");
    navigate("/account");
  }

  async function placeOrder(shippingAddress) {
    if (!token) {
      throw new Error("Please sign in before placing your order.");
    }

    const order = await createOrder({
      items: cart.map(({ productId, size, quantity }) => ({ productId, size, quantity })),
      shippingAddress,
    }, token);
    setOrderDetails(order);
    setOrders((previous) => [order, ...previous.filter((item) => item.orderNumber !== order.orderNumber)]);
    setCart([]);
    navigate(`/order/${order.orderNumber}`);
  }

  const selectedProduct = routeProduct
    ? products.find((product) => product.id === routeProduct[1])
    : null;

  let page;
  if (route.path === "/" || route.path === "") {
    page = (
      <HomePage
        products={products}
        onShop={() => navigate("/products")}
        onCategory={(category) =>
          navigate(`/products?category=${encodeURIComponent(category)}`)
        }
      />
    );
  } else if (route.path === "/products") {
    page = (
      <CatalogPage
        products={products}
        initialCategory={route.params.get("category") || "All"}
        searchTerm={route.params.get("q") || ""}
        error={catalogError}
        onRetry={() => {
          setCatalogError("");
          getProducts().then(setProducts).catch((error) => setCatalogError(error.message));
        }}
      />
    );
  } else if (routeProduct) {
    page = selectedProduct ? (
      <ProductPage product={selectedProduct} onAdd={addToCart} />
    ) : (
      <EmptyState title="Finding that favorite?" message="That product isn’t in our edit." action="Shop all" onAction={() => navigate("/products")} />
    );
  } else if (route.path === "/cart") {
    page = (
      <CartPage
        items={cartLines}
        total={cartTotal}
        onQuantity={updateQuantity}
        onCheckout={() => navigate("/checkout")}
      />
    );
  } else if (route.path === "/checkout") {
    page = (
      <CheckoutPage
        items={cartLines}
        total={cartTotal}
        authenticated={Boolean(token)}
        onSignIn={() => navigate("/login")}
        onPlaceOrder={placeOrder}
      />
    );
  } else if (route.path === "/login" || route.path === "/signup") {
    page = (
      <AuthPage
        mode={route.path.slice(1)}
        onSubmit={submitAuth}
        onNavigate={navigate}
      />
    );
  } else if (route.path === "/account") {
    page = <AccountPage user={token ? user : null} orders={orders} ordersError={ordersError} onNavigate={navigate} onSignOut={() => {
      sessionStorage.removeItem(TOKEN_KEY);
      sessionStorage.removeItem(USER_KEY);
      setToken("");
      setUser(null);
      setOrders([]);
      setNotice("You’ve signed out.");
      navigate("/");
    }} />;
  } else if (routeOrder) {
    page = orderDetails ? (
      <OrderConfirmation order={orderDetails} onContinue={() => navigate("/products")} />
    ) : (
      <EmptyState
        title={orderError.includes("Sign in") ? "Your order is yours to see" : orderError ? "We couldn’t find that order" : "Loading your order"}
        message={orderError || "Finding your order details…"}
        action={orderError.includes("Sign in") ? "Sign in" : "Back to shop"}
        onAction={() => navigate(orderError.includes("Sign in") ? "/login" : "/products")}
      />
    );
  } else {
    page = <EmptyState title="This page is taking a day off" message="Explore the latest edit instead." action="Shop all" onAction={() => navigate("/products")} />;
  }

  return (
    <>
      <Header
        cartCount={cartCount}
        onSearch={(query) => navigate(`/products?q=${encodeURIComponent(query)}`)}
        onCategory={(category) => navigate(`/products?category=${encodeURIComponent(category)}`)}
        user={user}
      />
      <main>{page}</main>
      <Footer />
      {notice && <div className="toast" role="status">{notice}</div>}
    </>
  );
}

function Header({ cartCount, onSearch, onCategory, user }) {
  const [query, setQuery] = useState("");
  return (
    <>
      <div className="announcement">
        A little something extra: free shipping on orders over ₹1,499
      </div>
      <header className="site-header">
        <a className="brand" href="#/" aria-label="Zivora home">zivora<span>.</span></a>
        <nav className="main-nav" aria-label="Shop categories">
          {["Women", "Men", "Accessories", "Footwear"].map((category) => (
            <a href={`#/products?category=${encodeURIComponent(category)}`} key={category}>
              {category}
            </a>
          ))}
        </nav>
        <form className="search-form" onSubmit={(event) => {
          event.preventDefault();
          onSearch(query.trim());
        }}>
          <span aria-hidden="true">⌕</span>
          <input
            aria-label="Search products"
            placeholder="Search for something lovely"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
          />
          {query && <button aria-label="Clear search" onClick={() => setQuery("")} type="button">×</button>}
        </form>
        <div className="header-actions">
          <a className="account-link" href={user ? "#/account" : "#/login"}>
            <span className="action-icon" aria-hidden="true">♙</span>
            <span>{user ? "Account" : "Sign in"}</span>
          </a>
          <a className="bag-link" href="#/cart" aria-label={`Shopping bag, ${cartCount} items`}>
            <span className="action-icon" aria-hidden="true">♧</span>
            <span>Bag</span>
            <span className="bag-count">{cartCount}</span>
          </a>
        </div>
      </header>
    </>
  );
}

function HomePage({ products, onShop, onCategory }) {
  return (
    <div className="store-page">
      <section className="home-hero">
        <div className="hero-text">
          <p className="eyebrow">Good things, found here</p>
          <h1>Wear what<br />feels <em>like you.</em></h1>
          <p className="hero-description">
            A thoughtful edit of everyday favorites, made for your kind of day.
          </p>
          <button className="button button-dark" onClick={onShop} type="button">
            Explore the edit <span aria-hidden="true">→</span>
          </button>
          <div className="hero-note"><span>✳</span> A little more you, every day</div>
        </div>
        <div className="hero-visual">
          <img
            src="https://images.unsplash.com/photo-1529139574466-a303027c1d8b?auto=format&fit=crop&w=1400&q=90"
            alt="Fashion look from the Zivora everyday edit"
          />
          <div className="hero-caption"><span>THE EVERYDAY EDIT</span><strong>Find your new favorite.</strong></div>
          <span className="hero-sticker">NEW<br />SEASON</span>
        </div>
      </section>

      <section className="category-section">
        <div className="section-heading">
          <div><p className="eyebrow">Your next little thing</p><h2>Shop by mood</h2></div>
          <button className="text-link" onClick={onShop} type="button">View everything <span>→</span></button>
        </div>
        <div className="category-grid">
          {[
            ["Women", "The soft side of style", "category-women"],
            ["Men", "Made for every day", "category-men"],
            ["Accessories", "The finishing touches", "category-accessories"],
            ["Footwear", "Step into something good", "category-footwear"],
          ].map(([name, subtitle, style]) => (
            <button className={`category-tile ${style}`} key={name} onClick={() => onCategory(name)} type="button">
              <span className="category-kicker">THE ZIVORA EDIT</span>
              <strong>{name}</strong>
              <span className="category-subtitle">{subtitle}</span>
              <span className="category-arrow" aria-hidden="true">↗</span>
            </button>
          ))}
        </div>
      </section>

      <section className="product-section">
        <div className="section-heading">
          <div><p className="eyebrow">A few good finds</p><h2>Worth a closer look</h2></div>
          <a className="text-link" href="#/products">Shop all <span>→</span></a>
        </div>
        <div className="product-grid">
          {products.slice(0, 4).map((product, index) => (
            <ProductCard product={product} key={product.id} index={index} />
          ))}
        </div>
      </section>

      <section className="brand-note">
        <p className="eyebrow">A note from us</p>
        <h2>Style should feel<br /><em>like coming home.</em></h2>
        <p>Keep the things you love. Find the things you didn’t know you needed.</p>
        <button className="button button-outline" onClick={onShop} type="button">Find your next favorite</button>
      </section>
    </div>
  );
}

function CatalogPage({ products, initialCategory, searchTerm, error, onRetry }) {
  const [category, setCategory] = useState(initialCategory);
  const [sort, setSort] = useState("featured");
  const categories = ["All", "Women", "Men", "Accessories", "Footwear"];
  const filtered = products
    .filter((product) => category === "All" || product.category === category)
    .filter((product) => `${product.name} ${product.brand} ${product.category}`.toLowerCase().includes(searchTerm.toLowerCase()))
    .sort((a, b) => sort === "price-low" ? a.price - b.price : sort === "price-high" ? b.price - a.price : 0);

  useEffect(() => setCategory(initialCategory), [initialCategory]);

  return (
    <div className="store-page catalog-page">
      <div className="breadcrumbs"><a href="#/">Home</a><span>/</span><span>Shop</span>{category !== "All" && <><span>/</span><span>{category}</span></>}</div>
      <div className="catalog-heading">
        <div><p className="eyebrow">Thoughtfully picked for you</p><h1>{searchTerm ? `Results for “${searchTerm}”` : category === "All" ? "The good stuff" : `${category}, your way`}</h1></div>
        <label className="sort-control">Sort by
          <select value={sort} onChange={(event) => setSort(event.target.value)}>
            <option value="featured">Featured</option>
            <option value="price-low">Price: low to high</option>
            <option value="price-high">Price: high to low</option>
          </select>
        </label>
      </div>
      <div className="catalog-layout">
        <aside className="filters">
          <h2>Category</h2>
          {categories.map((item) => (
            <button className={category === item ? "filter-option active" : "filter-option"} key={item} onClick={() => setCategory(item)} type="button">
              <span>{item}</span><span>{item === "All" ? products.length : products.filter((p) => p.category === item).length}</span>
            </button>
          ))}
          <div className="filter-note"><span>✳</span><p>Good finds, chosen with a little more thought.</p></div>
        </aside>
        <div className="catalog-results">
          {error ? (
            <EmptyState title="We couldn’t load the edit" message={error} action="Try again" onAction={onRetry} />
          ) : filtered.length ? (
            <><p className="result-count">{filtered.length} lovely {filtered.length === 1 ? "find" : "finds"}</p><div className="product-grid">{filtered.map((product, index) => <ProductCard product={product} key={product.id} index={index} />)}</div></>
          ) : (
            <EmptyState title="No finds just yet" message="Try another search or browse the full edit." action="Shop everything" onAction={() => { setCategory("All"); window.location.hash = "/products"; }} />
          )}
        </div>
      </div>
    </div>
  );
}

function ProductCard({ product, index = 0 }) {
  return (
    <article className="product-card">
      <a className={`product-image product-tone-${index % 4}`} href={`#/product/${product.id}`}>
        <img loading="lazy" src={product.imageUrl} alt={product.name} onError={(event) => { event.currentTarget.style.display = "none"; }} />
        {product.badge && <span className="product-badge">{product.badge}</span>}
        <span className="quick-view">Take a look <span aria-hidden="true">↗</span></span>
      </a>
      <div className="product-meta"><span>{product.brand}</span><span>{product.category}</span></div>
      <a className="product-title" href={`#/product/${product.id}`}>{product.name}</a>
      <div className="product-price"><strong>{money.format(product.price)}</strong><del>{money.format(product.originalPrice)}</del><span>{Math.round((1 - product.price / product.originalPrice) * 100)}% off</span></div>
    </article>
  );
}

function ProductPage({ product, onAdd }) {
  const [size, setSize] = useState("");
  const [error, setError] = useState("");
  return (
    <div className="store-page detail-page">
      <div className="breadcrumbs"><a href="#/">Home</a><span>/</span><a href="#/products">Shop</a><span>/</span><span>{product.name}</span></div>
      <div className="detail-layout">
        <div className="detail-image"><img src={product.imageUrl} alt={product.name} onError={(event) => { event.currentTarget.style.display = "none"; }} /><span className="detail-image-mark">z.</span></div>
        <section className="detail-copy">
          <p className="eyebrow">{product.brand} · {product.category}</p>
          <h1>{product.name}</h1>
          <div className="detail-price"><strong>{money.format(product.price)}</strong><del>{money.format(product.originalPrice)}</del><span>{Math.round((1 - product.price / product.originalPrice) * 100)}% off</span></div>
          <p className="tax-note">Inclusive of all taxes</p>
          <p className="detail-description">{product.description}</p>
          <div className="size-heading"><strong>Choose your size</strong><span>Easy returns, always</span></div>
          <div className="size-options">{product.sizes.map((option) => <button className={size === option ? "size-option selected" : "size-option"} key={option} onClick={() => { setSize(option); setError(""); }} type="button">{option}</button>)}</div>
          {error && <p className="form-error" role="alert">{error}</p>}
          <button className="button button-dark add-button" onClick={() => size ? onAdd(product, size) : setError("Choose a size to add this to your bag.")} type="button">Add to bag <span aria-hidden="true">→</span></button>
          <div className="detail-perks"><p><span>✳</span> Thoughtfully selected</p><p><span>↺</span> Easy 7-day returns</p><p><span>♡</span> Made for the everyday</p></div>
        </section>
      </div>
    </div>
  );
}

function CartPage({ items, total, onQuantity, onCheckout }) {
  if (!items.length) return <EmptyState title="Your bag is taking a breather" message="There are plenty of good things waiting for you." action="Explore the edit" onAction={() => { window.location.hash = "/products"; }} />;
  return (
    <div className="store-page checkout-page">
      <div className="breadcrumbs"><a href="#/">Home</a><span>/</span><span>Your bag</span></div>
      <div className="page-title"><p className="eyebrow">The good finds</p><h1>Your bag <span>({items.reduce((sum, item) => sum + item.quantity, 0)} items)</span></h1></div>
      <div className="checkout-layout">
        <div className="bag-items">{items.map((item) => <div className="bag-item" key={`${item.product.id}-${item.size}`}>
          <a className="bag-image" href={`#/product/${item.product.id}`}><img src={item.product.imageUrl} alt="" onError={(event) => { event.currentTarget.style.display = "none"; }} /></a>
          <div className="bag-item-info"><span className="bag-brand">{item.product.brand}</span><a href={`#/product/${item.product.id}`}>{item.product.name}</a><span className="bag-detail">Size: {item.size}</span><div className="quantity-control"><button aria-label="Decrease quantity" onClick={() => onQuantity(item.product.id, item.size, item.quantity - 1)} type="button">−</button><span>{item.quantity}</span><button aria-label="Increase quantity" onClick={() => onQuantity(item.product.id, item.size, item.quantity + 1)} type="button">+</button></div></div>
          <strong className="bag-item-price">{money.format(item.product.price * item.quantity)}</strong>
        </div>)}</div>
        <OrderSummary total={total} onContinue={onCheckout} action="Continue to checkout" />
      </div>
    </div>
  );
}

function OrderSummary({ total, onContinue, action }) {
  const shipping = total >= 1499 || total === 0 ? 0 : 99;
  return (
    <aside className="order-summary">
      <h2>A little summary</h2>
      <div className="summary-row"><span>Items total</span><span>{money.format(total)}</span></div>
      <div className="summary-row"><span>Delivery</span><span className={shipping === 0 ? "free-delivery" : ""}>{shipping === 0 ? "On us" : money.format(shipping)}</span></div>
      <div className="summary-row summary-total"><strong>To pay</strong><strong>{money.format(total + shipping)}</strong></div>
      {total > 0 && onContinue && <button className="button button-dark full-button" onClick={onContinue} type="button">{action} <span aria-hidden="true">→</span></button>}
      <p className="summary-footnote"><span>♧</span> Pay for your order on delivery. No online payment is taken.</p>
    </aside>
  );
}

function CheckoutPage({ items, total, authenticated, onSignIn, onPlaceOrder }) {
  const [error, setError] = useState("");
  if (!items.length) return <EmptyState title="Your bag is empty" message="Add something you love before checking out." action="Go shopping" onAction={() => { window.location.hash = "/products"; }} />;
  if (!authenticated) {
    return <EmptyState title="Sign in to place your order" message="Your bag will be here when you get back. Sign in or create an account to continue with Cash on Delivery." action="Sign in or create an account" onAction={onSignIn} />;
  }
  async function submit(event) {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    const shippingAddress = Object.fromEntries(formData.entries());
    if (!/^\d{6}$/.test(shippingAddress.pincode)) {
      setError("Enter a valid 6-digit PIN code.");
      return;
    }
    setError("");
    try {
      await onPlaceOrder(shippingAddress);
    } catch (orderError) {
      setError(orderError.message);
    }
  }
  return (
    <div className="store-page checkout-page">
      <div className="breadcrumbs"><a href="#/">Home</a><span>/</span><a href="#/cart">Your bag</a><span>/</span><span>Checkout</span></div>
      <div className="page-title"><p className="eyebrow">Almost yours</p><h1>Where should we send it?</h1></div>
      <div className="checkout-layout">
        <form className="shipping-form" onSubmit={submit}>
          <h2>Delivery details</h2>
          <p>Your delivery details are saved with your order.</p>
          <div className="form-grid">
            <label className="form-field">Full name<input name="name" autoComplete="name" required maxLength={100} /></label>
            <label className="form-field">Email address<input name="email" type="email" autoComplete="email" required maxLength={254} /></label>
            <label className="form-field span-two">Address<input name="address" autoComplete="street-address" required maxLength={200} /></label>
            <label className="form-field">City<input name="city" autoComplete="address-level2" required maxLength={80} /></label>
            <label className="form-field">PIN code<input name="pincode" inputMode="numeric" autoComplete="postal-code" required maxLength={6} pattern="\d{6}" /></label>
            <label className="form-field span-two">Phone number<input name="phone" type="tel" autoComplete="tel" required maxLength={20} pattern="[+0-9() -]{7,20}" title="Enter a phone number using 7 to 20 digits, spaces, +, parentheses, or hyphens." /></label>
          </div>
          <div className="demo-payment"><span className="demo-payment-icon">✓</span><div><strong>Cash on Delivery</strong><span>Pay the delivery partner when your order arrives.</span></div></div>
          {error && <p className="form-error" role="alert">{error}</p>}
          <button className="button button-dark full-button" type="submit">Place COD order <span aria-hidden="true">→</span></button>
        </form>
        <OrderSummary total={total} />
      </div>
    </div>
  );
}

function AuthPage({ mode, onSubmit, onNavigate }) {
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  async function submit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    const values = Object.fromEntries(new FormData(event.currentTarget).entries());
    try {
      await onSubmit(mode, values);
    } catch (authError) {
      setError(authError.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="auth-page store-page">
      <section className="auth-art"><span className="auth-orbit" /><span className="auth-mark">z.</span><p className="eyebrow">Good to have you here</p><h1>Your style.<br /><em>Your story.</em></h1><p>Little finds that feel a lot like you.</p></section>
      <form className="auth-form" onSubmit={submit}>
        <p className="eyebrow">{mode === "signup" ? "Join the good list" : "Welcome back"}</p>
        <h2>{mode === "signup" ? "Make yourself at home." : "Let’s pick up where you left off."}</h2>
        <p className="auth-subtitle">{mode === "signup" ? "Create an account to keep your favorites close." : "Sign in to find your favorites and orders."}</p>
        {mode === "signup" && <label className="form-field">Full name<input name="fullName" autoComplete="name" required maxLength={100} /></label>}
        <label className="form-field">Email address<input name="email" type="email" autoComplete="email" required maxLength={254} /></label>
        {mode === "signup" && <label className="form-field">Phone (optional)<input name="mobile" type="tel" autoComplete="tel" maxLength={30} /></label>}
        <label className="form-field">Password<input name="password" type="password" autoComplete={mode === "signup" ? "new-password" : "current-password"} required minLength={8} maxLength={100} /><span className="field-hint">At least 8 characters</span></label>
        {error && <p className="form-error" role="alert">{error}</p>}
        <button className="button button-dark full-button" disabled={busy} type="submit">{busy ? "One moment…" : mode === "signup" ? "Create account" : "Sign in"} <span aria-hidden="true">→</span></button>
        <p className="auth-switch">{mode === "signup" ? "Already part of the good list?" : "New around here?"} <button onClick={() => onNavigate(mode === "signup" ? "/login" : "/signup")} type="button">{mode === "signup" ? "Sign in" : "Create an account"}</button></p>
      </form>
    </div>
  );
}

function AccountPage({ user, orders, ordersError, onNavigate, onSignOut }) {
  if (!user) return <EmptyState title="Your corner of Zivora" message="Sign in to keep your account close." action="Sign in" onAction={() => onNavigate("/login")} />;
  return (
    <div className="store-page account-page">
      <div className="breadcrumbs"><a href="#/">Home</a><span>/</span><span>Your account</span></div>
      <p className="eyebrow">A little space of your own</p><h1>Hello, {user.fullName}.</h1><p className="account-email">{user.email}</p>
      <div className="account-panel"><div className="section-heading"><div><p className="eyebrow">The things you’ve found</p><h2>Your orders</h2></div><button className="text-link" onClick={onSignOut} type="button">Sign out <span>→</span></button></div>
        {ordersError ? <p className="form-error" role="alert">Order history couldn’t be loaded: {ordersError}</p> : orders.length ? <div className="account-orders">{orders.map((order) => <a className="account-order" href={`#/order/${order.orderNumber}`} key={order.orderNumber}><div><strong>Order {order.orderNumber}</strong><span>{new Date(order.createdAt).toLocaleDateString("en-IN")} · {order.status}</span></div><span>{money.format(order.totalAmount)} · COD</span><span aria-hidden="true">→</span></a>)}</div> : <p className="empty-orders">Your first order will feel right at home here.</p>}
      </div>
    </div>
  );
}

function OrderConfirmation({ order, onContinue }) {
  return (
    <div className="store-page confirmation-page">
      <span className="confirmation-icon" aria-hidden="true">✓</span>
      <p className="eyebrow">A good choice</p>
      <h1>Your order is in.</h1>
      <p>Order <strong>{order.orderNumber}</strong> · {order.itemCount} {order.itemCount === 1 ? "item" : "items"}</p>
      <div className="confirmation-total"><span>Order total</span><strong>{money.format(order.totalAmount)}</strong></div>
      <div className="demo-notice"><strong>Cash on Delivery · {order.status}</strong><span>Pay the delivery partner when your order arrives. Your order and delivery details are saved to your account.</span></div>
      <p className="confirmation-address">{order.shippingAddress.name}<br />{order.shippingAddress.address}, {order.shippingAddress.city} — {order.shippingAddress.pincode}</p>
      <button className="button button-dark" onClick={onContinue} type="button">Keep exploring <span aria-hidden="true">→</span></button>
    </div>
  );
}

function EmptyState({ title, message, action, onAction }) {
  return (
    <section className="empty-state store-page">
      <span className="empty-mark" aria-hidden="true">z.</span>
      <p className="eyebrow">A little pause</p>
      <h1>{title}</h1>
      <p>{message}</p>
      <button className="button button-dark" onClick={onAction} type="button">{action} <span aria-hidden="true">→</span></button>
    </section>
  );
}

function Footer() {
  return (
    <footer className="site-footer">
      <a className="brand" href="#/" aria-label="Zivora home">zivora<span>.</span></a>
      <p>Made for the good in everyday.</p>
      <nav aria-label="Footer navigation"><a href="#/products">Shop</a><a href="#/account">Your account</a><a href="#/cart">Your bag</a></nav>
      <span>© {new Date().getFullYear()} Zivora</span>
    </footer>
  );
}

export default App;
